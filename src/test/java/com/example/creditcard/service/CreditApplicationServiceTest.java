package com.example.creditcard.service;

import com.example.creditcard.api.dto.ApplicationRequest;
import com.example.creditcard.model.ApplicationStatus;
import com.example.creditcard.model.CardTier;
import com.example.creditcard.model.CreditApplication;
import com.example.creditcard.model.VirtualCard;
import com.example.creditcard.repository.ApplicationRepository;
import com.example.creditcard.repository.VirtualCardRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class CreditApplicationServiceTest {
    @Mock ApplicationRepository applications;
    @Mock VirtualCardRepository cards;
    @Mock PasswordEncoder encoder;

    @Test void mapsScoresToCardTypesAndLimits() {
        assertEquals(CardTier.PLATINUM, CreditApplicationService.tierFor(500));
        assertEquals(new BigDecimal("40000"), CreditApplicationService.limitFor(CardTier.PLATINUM));
        assertEquals(CardTier.GOLD, CreditApplicationService.tierFor(300));
        assertEquals(new BigDecimal("20000"), CreditApplicationService.limitFor(CardTier.GOLD));
        assertEquals(CardTier.VISA, CreditApplicationService.tierFor(150));
        assertEquals(new BigDecimal("10000"), CreditApplicationService.limitFor(CardTier.VISA));
        assertNull(CreditApplicationService.tierFor(50));
    }

    @Test void savesApplicationAndIssuesTierCardForApprovedScore() {
        when(encoder.encode(any())).thenReturn("bcrypt-hash");
        when(applications.save(any(CreditApplication.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cards.save(any(VirtualCard.class))).thenAnswer(inv -> inv.getArgument(0));
        var service = new CreditApplicationService(applications, cards, new CreditScoreService(), encoder);
        when(applications.findTopByDocumentNumberIgnoreCaseOrderByCreatedAtDesc("P123456")).thenReturn(Optional.empty());
        var response = service.submit(request(new BigDecimal("250000"), 0));
        assertEquals(ApplicationStatus.APPROVED, response.applicationStatus());
        assertEquals(500, response.creditScore());
        assertEquals(CardTier.PLATINUM, response.cardType());
        assertEquals(new BigDecimal("40000"), response.creditLimit());
        assertTrue(response.oneTimeCardNumber().matches("[0-9]{16}"));
        assertTrue(response.initialPin().matches("[0-9]{4}"));
        verify(cards).save(any(VirtualCard.class));
    }

    @Test void requestsDocumentsAndDoesNotCreateCardForScoreFifty() {
        when(applications.save(any(CreditApplication.class))).thenAnswer(inv -> inv.getArgument(0));
        var service = new CreditApplicationService(applications, cards, new CreditScoreService(), encoder);
        when(applications.findTopByDocumentNumberIgnoreCaseOrderByCreatedAtDesc("P123456")).thenReturn(Optional.empty());
        var response = service.submit(request(new BigDecimal("30000"), 0));
        assertEquals(ApplicationStatus.ADDITIONAL_DOCUMENTS_REQUIRED, response.applicationStatus());
        assertNull(response.cardType());
        verifyNoInteractions(cards, encoder);
    }

    @Test void usesPreviouslyStoredScoreBeforeCalculatingFromSalary() {
        var previous = new CreditApplication("Rahul Sharma", "rahul@example.com", "+1 555 0100", "SALARIED",
                new BigDecimal("250000"), "PASSPORT", "P123456", 0, 150, ApplicationStatus.APPROVED);
        when(applications.findTopByDocumentNumberIgnoreCaseOrderByCreatedAtDesc("P123456")).thenReturn(Optional.of(previous));
        when(applications.save(any(CreditApplication.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cards.save(any(VirtualCard.class))).thenAnswer(inv -> inv.getArgument(0));
        when(encoder.encode(any())).thenReturn("bcrypt-hash");
        var service = new CreditApplicationService(applications, cards, new CreditScoreService(), encoder);

        var response = service.submit(request(new BigDecimal("250000"), 0));

        assertEquals(150, response.creditScore());
        assertEquals(CardTier.VISA, response.cardType());
    }

    private ApplicationRequest request(BigDecimal salary, int existingCards) {
        return new ApplicationRequest("Rahul Sharma", "rahul@example.com", "+1 555 0100", "SALARIED", salary,
                "PASSPORT", "P123456", existingCards);
    }
}
