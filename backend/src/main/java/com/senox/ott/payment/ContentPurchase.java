package com.senox.ott.payment;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "content_purchases")
public class ContentPurchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(name = "content_title_id", nullable = false)
    private Long contentTitleId;
    @Column(name = "purchase_type", nullable = false)
    private String purchaseType;
    @Column(name = "transaction_id")
    private Long transactionId;
    @Column(name = "access_expires_at")
    private Instant accessExpiresAt;
    @Column(name = "first_played_at")
    private Instant firstPlayedAt;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getContentTitleId() { return contentTitleId; }
    public void setContentTitleId(Long contentTitleId) { this.contentTitleId = contentTitleId; }
    public String getPurchaseType() { return purchaseType; }
    public void setPurchaseType(String purchaseType) { this.purchaseType = purchaseType; }
    public Long getTransactionId() { return transactionId; }
    public void setTransactionId(Long transactionId) { this.transactionId = transactionId; }
    public Instant getAccessExpiresAt() { return accessExpiresAt; }
    public void setAccessExpiresAt(Instant accessExpiresAt) { this.accessExpiresAt = accessExpiresAt; }
    public Instant getFirstPlayedAt() { return firstPlayedAt; }
    public void setFirstPlayedAt(Instant firstPlayedAt) { this.firstPlayedAt = firstPlayedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
