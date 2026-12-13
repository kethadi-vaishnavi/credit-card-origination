package com.example.creditcard.service;

import com.example.creditcard.repository.VirtualCardRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CardActivationService {
    private final VirtualCardRepository cards;
    private final PasswordEncoder passwordEncoder;
    public CardActivationService(VirtualCardRepository cards, PasswordEncoder passwordEncoder) { this.cards = cards; this.passwordEncoder = passwordEncoder; }

    @Transactional
    public void activate(Long cardId, String pin) {
        var card = cards.findById(cardId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Card not found"));
        if (card.isActive()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Card is already active");
        card.activate(passwordEncoder.encode(pin));
        cards.save(card);
    }
}
