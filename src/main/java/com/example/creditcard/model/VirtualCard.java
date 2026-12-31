package com.example.creditcard.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "virtual_cards", uniqueConstraints = @UniqueConstraint(name = "uk_card_application", columnNames = "application_id"))
public class VirtualCard {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "application_id", nullable = false, unique = true) private CreditApplication application;
    @Column(nullable = false, unique = true, length = 16) private String cardNumber;
    @Column(nullable = false) private LocalDate expiryDate;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16) private CardTier cardTier;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal creditLimit;
    @Column(nullable = false, length = 100) private String pinHash;
    @Column(nullable = false) private boolean firstTimePinChanged;
    protected VirtualCard() {}
    public VirtualCard(CreditApplication application, String cardNumber, LocalDate expiryDate, CardTier cardTier, BigDecimal creditLimit, String pinHash) {
        this.application = application; this.cardNumber = cardNumber; this.expiryDate = expiryDate; this.cardTier = cardTier; this.creditLimit = creditLimit; this.pinHash = pinHash;
    }
    public Long getId() { return id; }
    public String getCardNumber() { return cardNumber; }
    public String getPinHash() { return pinHash; }
    public CreditApplication getApplication() { return application; }
    public CardTier getCardTier() { return cardTier; }
    public BigDecimal getCreditLimit() { return creditLimit; }
    public boolean isFirstTimePinChanged() { return firstTimePinChanged; }
    public void changePin(String encodedPin) { this.pinHash = encodedPin; this.firstTimePinChanged = true; }
}
