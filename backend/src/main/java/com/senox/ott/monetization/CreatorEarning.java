package com.senox.ott.monetization;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "creator_earnings")
public class CreatorEarning {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "creator_id", nullable = false)
    private Long creatorId;
    @Column(name = "period_key", nullable = false)
    private String periodKey;
    @Column(name = "total_watch_seconds", nullable = false)
    private long totalWatchSeconds = 0L;
    @Column(name = "pool_share_percent", nullable = false)
    private BigDecimal poolSharePercent = BigDecimal.ZERO;
    @Column(name = "gross_earning_inr", nullable = false)
    private BigDecimal grossEarningInr = BigDecimal.ZERO;
    @Column(name = "platform_commission_inr", nullable = false)
    private BigDecimal platformCommissionInr = BigDecimal.ZERO;
    @Column(name = "tds_deducted_inr", nullable = false)
    private BigDecimal tdsDeductedInr = BigDecimal.ZERO;
    @Column(name = "net_earning_inr", nullable = false)
    private BigDecimal netEarningInr = BigDecimal.ZERO;
    @Column(name = "rule_version", nullable = false)
    private int ruleVersion;
    @Column(nullable = false)
    private String status = "ACCRUED";
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCreatorId() { return creatorId; }
    public void setCreatorId(Long creatorId) { this.creatorId = creatorId; }
    public String getPeriodKey() { return periodKey; }
    public void setPeriodKey(String periodKey) { this.periodKey = periodKey; }
    public long getTotalWatchSeconds() { return totalWatchSeconds; }
    public void setTotalWatchSeconds(long totalWatchSeconds) { this.totalWatchSeconds = totalWatchSeconds; }
    public BigDecimal getPoolSharePercent() { return poolSharePercent; }
    public void setPoolSharePercent(BigDecimal poolSharePercent) { this.poolSharePercent = poolSharePercent; }
    public BigDecimal getGrossEarningInr() { return grossEarningInr; }
    public void setGrossEarningInr(BigDecimal grossEarningInr) { this.grossEarningInr = grossEarningInr; }
    public BigDecimal getPlatformCommissionInr() { return platformCommissionInr; }
    public void setPlatformCommissionInr(BigDecimal platformCommissionInr) { this.platformCommissionInr = platformCommissionInr; }
    public BigDecimal getTdsDeductedInr() { return tdsDeductedInr; }
    public void setTdsDeductedInr(BigDecimal tdsDeductedInr) { this.tdsDeductedInr = tdsDeductedInr; }
    public BigDecimal getNetEarningInr() { return netEarningInr; }
    public void setNetEarningInr(BigDecimal netEarningInr) { this.netEarningInr = netEarningInr; }
    public int getRuleVersion() { return ruleVersion; }
    public void setRuleVersion(int ruleVersion) { this.ruleVersion = ruleVersion; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
