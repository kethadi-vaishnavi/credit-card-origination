package com.example.creditcard.service;

import com.example.creditcard.api.dto.ApplicationRequest;
import com.example.creditcard.model.ApplicationStatus;
import com.example.creditcard.model.CardTier;
import com.example.creditcard.model.CreditApplication;
import com.example.creditcard.model.VirtualCard;
import com.example.creditcard.repository.ApplicationRepository;
import com.example.creditcard.repository.VirtualCardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreditApplicationServiceTest {
    @Mock ApplicationRepository applications;
    @Mock VirtualCardRepository cards;
    CreditApplicationService service;

    @BeforeEach void setUp() { service = new CreditApplicationService(applications, cards); }

    @Test void rejectsWhenScoreOrIncomeIsBelowThreshold() {
        when(applications.existsByNationalIdAndStatus("ID-1", ApplicationStatus.APPROVED)).thenReturn(false);
        when(applications.save(any(CreditApplication.class))).thenAnswer(invocation -> {
            CreditApplication app = invocation.getArgument(0);
            return app;
        });
        var response = service.submit(new ApplicationRequest("Jane Doe", "jane@example.com", "ID-1", new BigDecimal("50000"), 599));
        assertEquals(ApplicationStatus.REJECTED, response.status());
        assertEquals("Credit score is below 600", response.rejectionReason());
        verifyNoInteractions(cards);
    }

    @Test void allocatesPremiumTierAtIncomeThreshold() {
        when(applications.existsByNationalIdAndStatus("ID-2", ApplicationStatus.APPROVED)).thenReturn(false);
        when(applications.save(any(CreditApplication.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(cards.save(any(VirtualCard.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var response = service.submit(new ApplicationRequest("John Doe", "john@example.com", "ID-2", new BigDecimal("80000"), 750));
        assertEquals(ApplicationStatus.APPROVED, response.status());
        assertEquals(CardTier.PREMIUM, response.cardTier());
        assertEquals(new BigDecimal("10000"), response.creditLimit());
    }

    @Test void allocatesStandardTierBelowPremiumThreshold() {
        when(applications.existsByNationalIdAndStatus("ID-3", ApplicationStatus.APPROVED)).thenReturn(false);
        when(applications.save(any(CreditApplication.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(cards.save(any(VirtualCard.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var response = service.submit(new ApplicationRequest("John Doe", "john@example.com", "ID-3", new BigDecimal("79999.99"), 750));
        assertEquals(CardTier.STANDARD, response.cardTier());
        assertEquals(new BigDecimal("3000"), response.creditLimit());
    }

    @Test void returnsConflictForExistingApprovedApplicant() {
        when(applications.existsByNationalIdAndStatus("ID-4", ApplicationStatus.APPROVED)).thenReturn(true);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.submit(new ApplicationRequest("John Doe", "john@example.com", "ID-4", new BigDecimal("90000"), 750)));
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(applications, never()).save(any());
        verifyNoInteractions(cards);
    }
}
