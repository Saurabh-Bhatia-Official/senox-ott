package com.senox.ott.advertising;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "ad_campaigns")
public class AdCampaign {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "advertiser_id", nullable = false)
    private Long advertiserId;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String status = "DRAFT";
    @Column(name = "budget_inr", nullable = false)
    private BigDecimal budgetInr;
    @Column(name = "spent_inr", nullable = false)
    private BigDecimal spentInr = BigDecimal.ZERO;
    @Column(name = "cpm_inr", nullable = false)
    private BigDecimal cpmInr;
    @Column(name = "daily_frequency_cap", nullable = false)
    private int dailyFrequencyCap = 5;
    @Column(name = "start_at")
    private Instant startAt;
    @Column(name = "end_at")
    private Instant endAt;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAdvertiserId() { return advertiserId; }
    public void setAdvertiserId(Long advertiserId) { this.advertiserId = advertiserId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getBudgetInr() { return budgetInr; }
    public void setBudgetInr(BigDecimal budgetInr) { this.budgetInr = budgetInr; }
    public BigDecimal getSpentInr() { return spentInr; }
    public void setSpentInr(BigDecimal spentInr) { this.spentInr = spentInr; }
    public BigDecimal getCpmInr() { return cpmInr; }
    public void setCpmInr(BigDecimal cpmInr) { this.cpmInr = cpmInr; }
    public int getDailyFrequencyCap() { return dailyFrequencyCap; }
    public void setDailyFrequencyCap(int dailyFrequencyCap) { this.dailyFrequencyCap = dailyFrequencyCap; }
    public Instant getStartAt() { return startAt; }
    public void setStartAt(Instant startAt) { this.startAt = startAt; }
    public Instant getEndAt() { return endAt; }
    public void setEndAt(Instant endAt) { this.endAt = endAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
