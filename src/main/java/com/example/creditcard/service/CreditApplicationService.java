package com.example.creditcard.service;

import com.example.creditcard.api.dto.ApplicationRequest;
import com.example.creditcard.api.dto.ApplicationResponse;
import com.example.creditcard.model.*;
import com.example.creditcard.repository.ApplicationRepository;
import com.example.creditcard.repository.VirtualCardRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;

@Service
public class CreditApplicationService {
    private static final BigDecimal MINIMUM_INCOME = new BigDecimal("20000");
    private static final BigDecimal PREMIUM_THRESHOLD = new BigDecimal("80000");
    private static final SecureRandom RANDOM = new SecureRandom();
    private final ApplicationRepository applicationRepository;
    private final VirtualCardRepository cardRepository;

    public CreditApplicationService(ApplicationRepository applicationRepository, VirtualCardRepository cardRepository) {
        this.applicationRepository = applicationRepository; this.cardRepository = cardRepository;
    }

    @Transactional
    public ApplicationResponse submit(ApplicationRequest request) {
        if (applicationRepository.existsByNationalIdAndStatus(request.nationalId(), ApplicationStatus.APPROVED)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An approved application already exists for this nationalId");
        }
        CreditApplication application = new CreditApplication(request.applicantName(), request.email(), request.nationalId(), request.annualIncome(), request.creditScore());
        String rejection = rejectionReason(request.creditScore(), request.annualIncome());
        if (rejection != null) {
            application.decide(ApplicationStatus.REJECTED, rejection);
            application = applicationRepository.save(application);
            return new ApplicationResponse(application.getId(), application.getStatus(), null, null, null, application.getRejectionReason());
        }
        application.decide(ApplicationStatus.APPROVED, null);
        application = applicationRepository.save(application);
        boolean premium = request.annualIncome().compareTo(PREMIUM_THRESHOLD) >= 0;
        CardTier tier = premium ? CardTier.PREMIUM : CardTier.STANDARD;
        BigDecimal limit = premium ? new BigDecimal("10000") : new BigDecimal("3000");
        VirtualCard card = cardRepository.save(new VirtualCard(application, cardNumber(), LocalDate.now().plusYears(5), cvv(), tier, limit));
        return new ApplicationResponse(application.getId(), application.getStatus(), card.getId(), card.getCardTier(), card.getCreditLimit(), null);
    }

    static String rejectionReason(int creditScore, BigDecimal income) {
        if (creditScore < 600 && income.compareTo(MINIMUM_INCOME) < 0) return "Credit score is below 600 and annual income is below 20000";
        if (creditScore < 600) return "Credit score is below 600";
        if (income.compareTo(MINIMUM_INCOME) < 0) return "Annual income is below 20000";
        return null;
    }

    private String cardNumber() {
        StringBuilder value = new StringBuilder(16);
        value.append(1 + RANDOM.nextInt(9));
        for (int i = 1; i < 16; i++) value.append(RANDOM.nextInt(10));
        return value.toString();
    }
    private String cvv() { return String.format("%03d", RANDOM.nextInt(1000)); }
}
