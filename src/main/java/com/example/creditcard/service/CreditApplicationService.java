package com.example.creditcard.service;

import com.example.creditcard.api.dto.ApplicationRequest;
import com.example.creditcard.api.dto.ApplicationResponse;
import com.example.creditcard.model.*;
import com.example.creditcard.repository.ApplicationRepository;
import com.example.creditcard.repository.VirtualCardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;

@Service
public class CreditApplicationService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final ApplicationRepository applications;
    private final VirtualCardRepository cards;
    private final CreditScoreService scoreService;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    public CreditApplicationService(ApplicationRepository applications, VirtualCardRepository cards, CreditScoreService scoreService,
                                    org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
        this.applications = applications; this.cards = cards; this.scoreService = scoreService; this.passwordEncoder = passwordEncoder;
    }
    @Transactional
    public ApplicationResponse submit(ApplicationRequest request) {
        Integer existingScore = applications.findTopByDocumentNumberIgnoreCaseOrderByCreatedAtDesc(request.documentNumber())
                .map(CreditApplication::getCreditScore).orElse(null);
        int score = scoreService.calculate(request.annualSalary(), request.existingCreditCards(), existingScore);
        CardTier tier = tierFor(score);
        ApplicationStatus status = tier == null ? ApplicationStatus.ADDITIONAL_DOCUMENTS_REQUIRED : ApplicationStatus.APPROVED;
        CreditApplication application = applications.save(new CreditApplication(request.name(), request.email(), request.phoneNumber(),
                request.employmentType(), request.annualSalary(), request.documentType(), request.documentNumber(),
                request.existingCreditCards(), score, status));
        if (tier == null) return new ApplicationResponse(application.getId(), status, score, null, null, null, null, null,
                "Additional documents are required before a card can be issued.");
        BigDecimal limit = limitFor(tier);
        String number = cardNumber();
        String initialPin = String.format("%04d", RANDOM.nextInt(10_000));
        cards.save(new VirtualCard(application, number, LocalDate.now().plusYears(5), tier, limit, passwordEncoder.encode(initialPin)));
        return new ApplicationResponse(application.getId(), status, score, tier, limit, mask(number), number, initialPin,
                "Save the card number and initial PIN now. They are shown only in this issuance response.");
    }
    public static CardTier tierFor(int score) {
        return switch (score) { case 500 -> CardTier.PLATINUM; case 300 -> CardTier.GOLD; case 150 -> CardTier.VISA; default -> null; };
    }
    public static BigDecimal limitFor(CardTier tier) {
        return switch (tier) { case PLATINUM -> new BigDecimal("40000"); case GOLD -> new BigDecimal("20000"); case VISA -> new BigDecimal("10000"); };
    }
    private String cardNumber() { StringBuilder n = new StringBuilder("4"); for (int i=1;i<16;i++) n.append(RANDOM.nextInt(10)); return n.toString(); }
    private String mask(String number) { return "**** **** **** " + number.substring(12); }
}
