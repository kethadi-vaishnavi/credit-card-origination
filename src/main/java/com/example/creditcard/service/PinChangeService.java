package com.example.creditcard.service;

import com.example.creditcard.api.dto.ChangePinRequest;
import com.example.creditcard.model.PinAudit;
import com.example.creditcard.repository.PinAuditRepository;
import com.example.creditcard.repository.VirtualCardRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PinChangeService {
    private final VirtualCardRepository cards;
    private final PinAuditRepository audits;
    private final PasswordEncoder encoder;
    public PinChangeService(VirtualCardRepository cards, PinAuditRepository audits, PasswordEncoder encoder) { this.cards = cards; this.audits = audits; this.encoder = encoder; }
    @Transactional
    public void change(ChangePinRequest request) {
        var card = cards.findByCardNumber(request.cardNumber()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Card not found"));
        if (card.isFirstTimePinChanged()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Initial PIN has already been changed");
        if (!card.getApplication().getDocumentNumber().equalsIgnoreCase(request.documentNumber()) || !encoder.matches(request.initialPin(), card.getPinHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Initial PIN or identity document did not match");
        }
        if (!request.newPin().equals(request.confirmationPin())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New PIN and confirmation do not match");
        if (encoder.matches(request.newPin(), card.getPinHash())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New PIN must differ from the initial PIN");
        card.changePin(encoder.encode(request.newPin()));
        cards.save(card);
        audits.save(new PinAudit(card, "PIN_CHANGED", "SUCCESS"));
    }
}
