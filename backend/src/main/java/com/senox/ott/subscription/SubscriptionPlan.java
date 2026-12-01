package com.senox.ott.subscription;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "subscription_plans")
public class SubscriptionPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String code;
    @Column(nullable = false)
    private String name;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(name = "tier_level", nullable = false)
    private String tierLevel;
    @Column(name = "billing_cycle", nullable = false)
    private String billingCycle;
    @Column(name = "price_inr", nullable = false)
    private BigDecimal priceInr;
    @Column(name = "max_resolution", nullable = false)
    private String maxResolution;
    @Column(name = "max_concurrent_streams", nullable = false)
    private int maxConcurrentStreams;
    @Column(name = "includes_premium_exclusive", nullable = false)
    private boolean includesPremiumExclusive;
    @Column(name = "trial_days", nullable = false)
    private int trialDays = 0;
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getTierLevel() { return tierLevel; }
    public void setTierLevel(String tierLevel) { this.tierLevel = tierLevel; }
    public String getBillingCycle() { return billingCycle; }
    public void setBillingCycle(String billingCycle) { this.billingCycle = billingCycle; }
    public BigDecimal getPriceInr() { return priceInr; }
    public void setPriceInr(BigDecimal priceInr) { this.priceInr = priceInr; }
    public String getMaxResolution() { return maxResolution; }
    public void setMaxResolution(String maxResolution) { this.maxResolution = maxResolution; }
    public int getMaxConcurrentStreams() { return maxConcurrentStreams; }
    public void setMaxConcurrentStreams(int maxConcurrentStreams) { this.maxConcurrentStreams = maxConcurrentStreams; }
    public boolean isIncludesPremiumExclusive() { return includesPremiumExclusive; }
    public void setIncludesPremiumExclusive(boolean includesPremiumExclusive) { this.includesPremiumExclusive = includesPremiumExclusive; }
    public int getTrialDays() { return trialDays; }
    public void setTrialDays(int trialDays) { this.trialDays = trialDays; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
