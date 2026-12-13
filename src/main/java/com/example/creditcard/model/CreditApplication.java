package com.example.creditcard.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "credit_applications", indexes = @Index(name = "idx_application_national_id", columnList = "national_id"))
public class CreditApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120) private String applicantName;
    @Column(nullable = false, length = 254) private String email;
    @Column(name = "national_id", nullable = false, length = 64) private String nationalId;
    @Column(nullable = false, precision = 14, scale = 2) private BigDecimal annualIncome;
    @Column(nullable = false) private int creditScore;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 16) private ApplicationStatus status;
    @Column(length = 255) private String rejectionReason;
    @Column(nullable = false, updatable = false) private Instant createdAt;

    protected CreditApplication() {}
    public CreditApplication(String applicantName, String email, String nationalId, BigDecimal annualIncome, int creditScore) {
        this.applicantName = applicantName; this.email = email; this.nationalId = nationalId;
        this.annualIncome = annualIncome; this.creditScore = creditScore;
    }
    @PrePersist void created() { createdAt = Instant.now(); }
    public Long getId() { return id; }
    public String getApplicantName() { return applicantName; }
    public String getEmail() { return email; }
    public String getNationalId() { return nationalId; }
    public BigDecimal getAnnualIncome() { return annualIncome; }
    public int getCreditScore() { return creditScore; }
    public ApplicationStatus getStatus() { return status; }
    public String getRejectionReason() { return rejectionReason; }
    public void decide(ApplicationStatus status, String rejectionReason) { this.status = status; this.rejectionReason = rejectionReason; }
}
