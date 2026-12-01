package com.senox.ott.payment;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "e_mandates")
public class EMandate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(name = "gateway_mandate_ref", nullable = false, unique = true)
    private String gatewayMandateRef;
    @Column(name = "payment_method", nullable = false)
    private String paymentMethod;
    @Column(nullable = false)
    private String status = "ACTIVE";
    @Column(name = "max_amount_inr", nullable = false)
    private BigDecimal maxAmountInr;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getGatewayMandateRef() { return gatewayMandateRef; }
    public void setGatewayMandateRef(String gatewayMandateRef) { this.gatewayMandateRef = gatewayMandateRef; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getMaxAmountInr() { return maxAmountInr; }
    public void setMaxAmountInr(BigDecimal maxAmountInr) { this.maxAmountInr = maxAmountInr; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
