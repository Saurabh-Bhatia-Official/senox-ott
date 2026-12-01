package com.senox.ott.subscription;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_subscriptions")
public class UserSubscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(name = "plan_id", nullable = false)
    private Long planId;
    @Column(name = "coupon_code")
    private String couponCode;
    @Column(nullable = false)
    private String status;
    @Column(name = "auto_renew", nullable = false)
    private boolean autoRenew = true;
    @Column(name = "mandate_id")
    private Long mandateId;
    @Column(name = "current_period_start", nullable = false)
    private Instant currentPeriodStart;
    @Column(name = "current_period_end", nullable = false)
    private Instant currentPeriodEnd;
    @Column(name = "next_billing_at")
    private Instant nextBillingAt;
    @Column(name = "pre_debit_notified_at")
    private Instant preDebitNotifiedAt;
    @Column(name = "cancelled_at")
    private Instant cancelledAt;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getPlanId() { return planId; }
    public void setPlanId(Long planId) { this.planId = planId; }
    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String couponCode) { this.couponCode = couponCode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isAutoRenew() { return autoRenew; }
    public void setAutoRenew(boolean autoRenew) { this.autoRenew = autoRenew; }
    public Long getMandateId() { return mandateId; }
    public void setMandateId(Long mandateId) { this.mandateId = mandateId; }
    public Instant getCurrentPeriodStart() { return currentPeriodStart; }
    public void setCurrentPeriodStart(Instant currentPeriodStart) { this.currentPeriodStart = currentPeriodStart; }
    public Instant getCurrentPeriodEnd() { return currentPeriodEnd; }
    public void setCurrentPeriodEnd(Instant currentPeriodEnd) { this.currentPeriodEnd = currentPeriodEnd; }
    public Instant getNextBillingAt() { return nextBillingAt; }
    public void setNextBillingAt(Instant nextBillingAt) { this.nextBillingAt = nextBillingAt; }
    public Instant getPreDebitNotifiedAt() { return preDebitNotifiedAt; }
    public void setPreDebitNotifiedAt(Instant preDebitNotifiedAt) { this.preDebitNotifiedAt = preDebitNotifiedAt; }
    public Instant getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(Instant cancelledAt) { this.cancelledAt = cancelledAt; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
