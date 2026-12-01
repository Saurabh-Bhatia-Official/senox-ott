package com.senox.ott.monetization;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "revenue_share_rules")
public class RevenueShareRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "version_number", nullable = false, unique = true)
    private int versionNumber;
    @Column(name = "creator_pool_percent", nullable = false)
    private BigDecimal creatorPoolPercent;
    @Column(name = "platform_commission_percent", nullable = false)
    private BigDecimal platformCommissionPercent;
    @Column(name = "tds_percent", nullable = false)
    private BigDecimal tdsPercent;
    @Column(name = "min_payout_threshold_inr", nullable = false)
    private BigDecimal minPayoutThresholdInr;
    @Column(name = "effective_from", nullable = false)
    private Instant effectiveFrom = Instant.now();
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "updated_by_admin_id")
    private Long updatedByAdminId;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getVersionNumber() { return versionNumber; }
    public void setVersionNumber(int versionNumber) { this.versionNumber = versionNumber; }
    public BigDecimal getCreatorPoolPercent() { return creatorPoolPercent; }
    public void setCreatorPoolPercent(BigDecimal creatorPoolPercent) { this.creatorPoolPercent = creatorPoolPercent; }
    public BigDecimal getPlatformCommissionPercent() { return platformCommissionPercent; }
    public void setPlatformCommissionPercent(BigDecimal platformCommissionPercent) { this.platformCommissionPercent = platformCommissionPercent; }
    public BigDecimal getTdsPercent() { return tdsPercent; }
    public void setTdsPercent(BigDecimal tdsPercent) { this.tdsPercent = tdsPercent; }
    public BigDecimal getMinPayoutThresholdInr() { return minPayoutThresholdInr; }
    public void setMinPayoutThresholdInr(BigDecimal minPayoutThresholdInr) { this.minPayoutThresholdInr = minPayoutThresholdInr; }
    public Instant getEffectiveFrom() { return effectiveFrom; }
    public void setEffectiveFrom(Instant effectiveFrom) { this.effectiveFrom = effectiveFrom; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Long getUpdatedByAdminId() { return updatedByAdminId; }
    public void setUpdatedByAdminId(Long updatedByAdminId) { this.updatedByAdminId = updatedByAdminId; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
