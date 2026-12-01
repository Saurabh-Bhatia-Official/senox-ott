package com.senox.ott.payment;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payment_transactions")
public class PaymentTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(name = "order_type", nullable = false)
    private String orderType;
    @Column(name = "reference_id")
    private Long referenceId;
    @Column(name = "gateway_order_id", nullable = false, unique = true)
    private String gatewayOrderId;
    @Column(name = "gateway_payment_id")
    private String gatewayPaymentId;
    @Column(name = "payment_method", nullable = false)
    private String paymentMethod;
    @Column(name = "base_amount_inr", nullable = false)
    private BigDecimal baseAmountInr;
    @Column(name = "gst_amount_inr", nullable = false)
    private BigDecimal gstAmountInr;
    @Column(name = "total_amount_inr", nullable = false)
    private BigDecimal totalAmountInr;
    @Column(nullable = false)
    private String currency = "INR";
    @Column(nullable = false)
    private String status;
    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;
    @Column(name = "gst_invoice_number", unique = true)
    private String gstInvoiceNumber;
    @Column(name = "invoice_issued_at")
    private Instant invoiceIssuedAt;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }
    public Long getReferenceId() { return referenceId; }
    public void setReferenceId(Long referenceId) { this.referenceId = referenceId; }
    public String getGatewayOrderId() { return gatewayOrderId; }
    public void setGatewayOrderId(String gatewayOrderId) { this.gatewayOrderId = gatewayOrderId; }
    public String getGatewayPaymentId() { return gatewayPaymentId; }
    public void setGatewayPaymentId(String gatewayPaymentId) { this.gatewayPaymentId = gatewayPaymentId; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public BigDecimal getBaseAmountInr() { return baseAmountInr; }
    public void setBaseAmountInr(BigDecimal baseAmountInr) { this.baseAmountInr = baseAmountInr; }
    public BigDecimal getGstAmountInr() { return gstAmountInr; }
    public void setGstAmountInr(BigDecimal gstAmountInr) { this.gstAmountInr = gstAmountInr; }
    public BigDecimal getTotalAmountInr() { return totalAmountInr; }
    public void setTotalAmountInr(BigDecimal totalAmountInr) { this.totalAmountInr = totalAmountInr; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
    public String getGstInvoiceNumber() { return gstInvoiceNumber; }
    public void setGstInvoiceNumber(String gstInvoiceNumber) { this.gstInvoiceNumber = gstInvoiceNumber; }
    public Instant getInvoiceIssuedAt() { return invoiceIssuedAt; }
    public void setInvoiceIssuedAt(Instant invoiceIssuedAt) { this.invoiceIssuedAt = invoiceIssuedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
