package com.example.creditcard.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "credit_applications", indexes = @Index(name = "idx_application_document", columnList = "document_number"))
public class CreditApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 120) private String name;
    @Column(nullable = false, length = 254) private String email;
    @Column(nullable = false, length = 24) private String phoneNumber;
    @Column(nullable = false, length = 32) private String employmentType;
    @Column(nullable = false, precision = 14, scale = 2) private BigDecimal annualSalary;
    @Column(nullable = false, length = 24) private String documentType;
    @Column(name = "document_number", nullable = false, length = 64) private String documentNumber;
    @Column(nullable = false) private int existingCreditCards;
    @Column(nullable = false) private int creditScore;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 32) private ApplicationStatus status;
    @Column(nullable = false, updatable = false) private Instant createdAt;
    protected CreditApplication() {}
    public CreditApplication(String name, String email, String phoneNumber, String employmentType, BigDecimal annualSalary,
                             String documentType, String documentNumber, int existingCreditCards, int creditScore, ApplicationStatus status) {
        this.name = name; this.email = email; this.phoneNumber = phoneNumber; this.employmentType = employmentType;
        this.annualSalary = annualSalary; this.documentType = documentType; this.documentNumber = documentNumber;
        this.existingCreditCards = existingCreditCards; this.creditScore = creditScore; this.status = status;
    }
    @PrePersist void created() { createdAt = Instant.now(); }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDocumentNumber() { return documentNumber; }
    public int getCreditScore() { return creditScore; }
    public ApplicationStatus getStatus() { return status; }
}
