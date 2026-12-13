package com.example.creditcard.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "virtual_cards", uniqueConstraints = @UniqueConstraint(name = "uk_card_application", columnNames = "application_id"))
public class VirtualCard {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "application_id", nullable = false, unique = true)
    private CreditApplication application;
    @Column(nullable = false, unique = true, length = 16) private String cardNumber;
    @Column(nullable = false) private LocalDate expiryDate;
    @Column(nullable = false, length = 3) private String cvv;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16) private CardTier cardTier;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal creditLimit;
    @Column(length = 100) private String pinHash;
    @Column(nullable = false) private boolean active;

    protected VirtualCard() {}
    public VirtualCard(CreditApplication application, String cardNumber, LocalDate expiryDate, String cvv, CardTier cardTier, BigDecimal creditLimit) {
        this.application = application; this.cardNumber = cardNumber; this.expiryDate = expiryDate;
        this.cvv = cvv; this.cardTier = cardTier; this.creditLimit = creditLimit; this.active = false;
    }
    public Long getId() { return id; }
    public CardTier getCardTier() { return cardTier; }
    public BigDecimal getCreditLimit() { return creditLimit; }
    public boolean isActive() { return active; }
    public void activate(String pinHash) { this.pinHash = pinHash; this.active = true; }
}
