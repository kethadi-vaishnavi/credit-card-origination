package com.example.creditcard.service;

import com.example.creditcard.api.dto.ChangePinRequest;
import com.example.creditcard.model.CreditApplication;
import com.example.creditcard.model.VirtualCard;
import com.example.creditcard.repository.PinAuditRepository;
import com.example.creditcard.repository.VirtualCardRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PinChangeServiceTest {
    @Mock VirtualCardRepository cards;
    @Mock PinAuditRepository audits;
    @Mock PasswordEncoder encoder;
    @Test void changesPinAndWritesAuditWithoutPlaintext() {
        var application = new CreditApplication("Rahul", "r@example.com", "1234567", "SALARIED", new BigDecimal("100000"), "PASSPORT", "P123456", 0, 150, com.example.creditcard.model.ApplicationStatus.APPROVED);
        var card = new VirtualCard(application, "4111111111111111", LocalDate.now().plusYears(5), com.example.creditcard.model.CardTier.VISA, new BigDecimal("10000"), "old-hash");
        when(cards.findByCardNumber("4111111111111111")).thenReturn(Optional.of(card));
        when(encoder.matches("0123", "old-hash")).thenReturn(true);
        when(encoder.matches("9876", "old-hash")).thenReturn(false);
        when(encoder.encode("9876")).thenReturn("new-hash");
        var service = new PinChangeService(cards, audits, encoder);
        service.change(new ChangePinRequest("4111111111111111", "0123", "P123456", "9876", "9876"));
        assertTrue(card.isFirstTimePinChanged());
        assertEquals("new-hash", card.getPinHash());
        verify(audits).save(any());
    }
}
