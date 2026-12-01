package com.senox.ott.monetization;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payout_requests")
public class PayoutRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "creator_id", nullable = false)
    private Long creatorId;
    @Column(name = "amount_inr", nullable = false)
    private BigDecimal amountInr;
    @Column(name = "tds_inr", nullable = false)
    private BigDecimal tdsInr;
    @Column(name = "net_payable_inr", nullable = false)
    private BigDecimal netPayableInr;
    @Column(nullable = false)
    private String status = "PENDING";
    @Column(name = "bank_reference")
    private String bankReference;
    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;
    @Column(name = "approved_by_admin_id")
    private Long approvedByAdminId;
    @Column(name = "requested_at", nullable = false)
    private Instant requestedAt = Instant.now();
    @Column(name = "processed_at")
    private Instant processedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCreatorId() { return creatorId; }
    public void setCreatorId(Long creatorId) { this.creatorId = creatorId; }
    public BigDecimal getAmountInr() { return amountInr; }
    public void setAmountInr(BigDecimal amountInr) { this.amountInr = amountInr; }
    public BigDecimal getTdsInr() { return tdsInr; }
    public void setTdsInr(BigDecimal tdsInr) { this.tdsInr = tdsInr; }
    public BigDecimal getNetPayableInr() { return netPayableInr; }
    public void setNetPayableInr(BigDecimal netPayableInr) { this.netPayableInr = netPayableInr; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getBankReference() { return bankReference; }
    public void setBankReference(String bankReference) { this.bankReference = bankReference; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public Long getApprovedByAdminId() { return approvedByAdminId; }
    public void setApprovedByAdminId(Long approvedByAdminId) { this.approvedByAdminId = approvedByAdminId; }
    public Instant getRequestedAt() { return requestedAt; }
    public void setRequestedAt(Instant requestedAt) { this.requestedAt = requestedAt; }
    public Instant getProcessedAt() { return processedAt; }
    public void setProcessedAt(Instant processedAt) { this.processedAt = processedAt; }
}
