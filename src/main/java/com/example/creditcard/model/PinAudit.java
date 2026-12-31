package com.example.creditcard.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name = "pin_audit_logs")
public class PinAudit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "card_id", nullable = false) private VirtualCard card;
    @Column(nullable = false, length = 32) private String action;
    @Column(nullable = false, length = 16) private String result;
    @Column(nullable = false, updatable = false) private Instant createdAt;
    protected PinAudit() {}
    public PinAudit(VirtualCard card, String action, String result) { this.card = card; this.action = action; this.result = result; }
    @PrePersist void created() { createdAt = Instant.now(); }
}
