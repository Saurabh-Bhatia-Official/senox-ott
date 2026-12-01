package com.senox.ott.payment;

import com.senox.ott.catalog.ContentTitle;
import com.senox.ott.catalog.ContentTitleRepository;
import com.senox.ott.common.ApiException;
import com.senox.ott.common.AuditLogService;
import com.senox.ott.config.AppProperties;
import com.senox.ott.notification.NotificationService;
import com.senox.ott.subscription.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class SubscriptionPaymentService {

    private final SubscriptionPlanRepository planRepository;
    private final CouponRepository couponRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final EMandateRepository mandateRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final RefundRepository refundRepository;
    private final ContentPurchaseRepository purchaseRepository;
    private final ContentTitleRepository contentRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;
    private final AppProperties properties;

    public SubscriptionPaymentService(SubscriptionPlanRepository planRepository,
                                      CouponRepository couponRepository,
                                      UserSubscriptionRepository userSubscriptionRepository,
                                      EMandateRepository mandateRepository,
                                      PaymentTransactionRepository transactionRepository,
                                      RefundRepository refundRepository,
                                      ContentPurchaseRepository purchaseRepository,
                                      ContentTitleRepository contentRepository,
                                      NotificationService notificationService,
                                      AuditLogService auditLogService,
                                      AppProperties properties) {
        this.planRepository = planRepository;
        this.couponRepository = couponRepository;
        this.userSubscriptionRepository = userSubscriptionRepository;
        this.mandateRepository = mandateRepository;
        this.transactionRepository = transactionRepository;
        this.refundRepository = refundRepository;
        this.purchaseRepository = purchaseRepository;
        this.contentRepository = contentRepository;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
        this.properties = properties;
    }

    @Transactional
    public Map<String, Object> subscribe(Long userId, Long planId, String paymentMethod, String couponCode, boolean autoRenew) {
        SubscriptionPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Subscription plan not found"));
        if (!plan.isActive()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Plan is inactive");
        }

        BigDecimal baseAmount = plan.getPriceInr();
        if (couponCode != null && !couponCode.isBlank()) {
            Coupon coupon = couponRepository.findByCodeIgnoreCaseAndActiveTrue(couponCode.trim())
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Invalid or expired coupon"));
            Instant now = Instant.now();
            if ((coupon.getValidFrom() != null && now.isBefore(coupon.getValidFrom()))
                    || (coupon.getValidUntil() != null && now.isAfter(coupon.getValidUntil()))) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Coupon is outside validity dates");
            }
            if (coupon.getMaxRedemptions() != null && coupon.getRedeemedCount() >= coupon.getMaxRedemptions()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Coupon redemption limit reached");
            }
            if ("PERCENT".equalsIgnoreCase(coupon.getDiscountType())) {
                BigDecimal discount = baseAmount.multiply(coupon.getDiscountValue())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                baseAmount = baseAmount.subtract(discount).max(BigDecimal.ZERO);
            } else {
                baseAmount = baseAmount.subtract(coupon.getDiscountValue()).max(BigDecimal.ZERO);
            }
            coupon.setRedeemedCount(coupon.getRedeemedCount() + 1);
            couponRepository.save(coupon);
        }

        // Cancel existing active subscription cleanly when upgrading/switching
        userSubscriptionRepository.findFirstByUserIdAndStatusOrderByCurrentPeriodEndDesc(userId, "ACTIVE")
                .ifPresent(existing -> {
                    existing.setStatus("CANCELLED");
                    existing.setAutoRenew(false);
                    existing.setCancelledAt(Instant.now());
                    userSubscriptionRepository.save(existing);
                });

        EMandate mandate = null;
        if (autoRenew && baseAmount.compareTo(BigDecimal.ZERO) > 0) {
            mandate = new EMandate();
            mandate.setUserId(userId);
            mandate.setGatewayMandateRef("MANDATE-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
            mandate.setPaymentMethod("UPI".equalsIgnoreCase(paymentMethod) ? "UPI_AUTOPAY" : paymentMethod.toUpperCase());
            mandate.setMaxAmountInr(baseAmount.multiply(BigDecimal.valueOf(1.25)).setScale(2, RoundingMode.HALF_UP));
            mandate = mandateRepository.save(mandate);
        }

        PaymentTransaction txn = recordSuccessfulTransaction(
                userId, "SUBSCRIPTION", plan.getId(), paymentMethod, baseAmount);

        Instant now = Instant.now();
        int days = switch (plan.getBillingCycle()) {
            case "ANNUAL" -> 365;
            case "QUARTERLY" -> 90;
            default -> 30;
        };
        if (plan.getTrialDays() > 0 && "FREE".equalsIgnoreCase(plan.getBillingCycle()) == false) {
            days += plan.getTrialDays();
        }
        Instant end = "FREE".equalsIgnoreCase(plan.getBillingCycle())
                ? now.plus(3650, ChronoUnit.DAYS)
                : now.plus(days, ChronoUnit.DAYS);

        UserSubscription sub = new UserSubscription();
        sub.setUserId(userId);
        sub.setPlanId(plan.getId());
        sub.setCouponCode(couponCode);
        sub.setStatus("ACTIVE");
        sub.setAutoRenew(autoRenew && !"FREE".equalsIgnoreCase(plan.getBillingCycle()));
        sub.setMandateId(mandate == null ? null : mandate.getId());
        sub.setCurrentPeriodStart(now);
        sub.setCurrentPeriodEnd(end);
        sub.setNextBillingAt(sub.isAutoRenew() ? end : null);
        sub = userSubscriptionRepository.save(sub);

        notificationService.sendInApp(userId, "Subscription Activated",
                "Plan " + plan.getName() + " is active. Invoice: " + txn.getGstInvoiceNumber());
        auditLogService.log("SUBSCRIPTION_PURCHASE", "USER_SUBSCRIPTION", sub.getId(),
                "Plan " + plan.getCode() + " total INR " + txn.getTotalAmountInr());

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("subscription", sub);
        out.put("plan", plan);
        out.put("transaction", txn);
        out.put("mandate", mandate);
        return out;
    }

    @Transactional
    public Map<String, Object> purchaseContent(Long userId, Long contentId, String purchaseType, String paymentMethod) {
        ContentTitle title = contentRepository.findById(contentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Content not found"));
        BigDecimal price;
        if ("PPV".equalsIgnoreCase(purchaseType)) {
            if (!title.isPpvEnabled() || title.getPpvPriceInr() == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Pay-per-view is not enabled for this title");
            }
            price = title.getPpvPriceInr();
        } else if ("RENTAL".equalsIgnoreCase(purchaseType)) {
            if (!title.isRentalEnabled() || title.getRentalPriceInr() == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Rental is not enabled for this title");
            }
            price = title.getRentalPriceInr();
        } else {
            throw new ApiException(HttpStatus.BAD_REQUEST, "purchaseType must be PPV or RENTAL");
        }

        PaymentTransaction txn = recordSuccessfulTransaction(
                userId, purchaseType.toUpperCase(), contentId, paymentMethod, price);

        ContentPurchase purchase = new ContentPurchase();
        purchase.setUserId(userId);
        purchase.setContentTitleId(contentId);
        purchase.setPurchaseType(purchaseType.toUpperCase());
        purchase.setTransactionId(txn.getId());
        if ("RENTAL".equalsIgnoreCase(purchaseType)) {
            // Rental window starts on first play (or max 30 days expiry if unplayed)
            purchase.setAccessExpiresAt(Instant.now().plus(30, ChronoUnit.DAYS));
        }
        purchase = purchaseRepository.save(purchase);

        notificationService.sendInApp(userId, purchaseType.toUpperCase() + " Confirmed",
                "Access unlocked for " + title.getTitle() + ". Invoice: " + txn.getGstInvoiceNumber());
        return Map.of("purchase", purchase, "transaction", txn);
    }

    @Transactional
    public UserSubscription cancelSubscription(Long userId) {
        UserSubscription sub = userSubscriptionRepository
                .findFirstByUserIdAndStatusOrderByCurrentPeriodEndDesc(userId, "ACTIVE")
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No active subscription found"));
        sub.setAutoRenew(false);
        sub.setStatus("CANCELLED");
        sub.setCancelledAt(Instant.now());
        if (sub.getMandateId() != null) {
            mandateRepository.findById(sub.getMandateId()).ifPresent(m -> {
                m.setStatus("CANCELLED");
                mandateRepository.save(m);
            });
        }
        auditLogService.log("SUBSCRIPTION_CANCEL", "USER_SUBSCRIPTION", sub.getId(), "Cancelled by user");
        return userSubscriptionRepository.save(sub);
    }

    @Transactional
    public Refund requestRefund(Long userId, Long transactionId, String reason) {
        PaymentTransaction txn = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Transaction not found"));
        if (!txn.getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not authorized");
        }
        Refund refund = new Refund();
        refund.setTransactionId(transactionId);
        refund.setUserId(userId);
        refund.setAmountInr(txn.getTotalAmountInr());
        refund.setReason(reason);
        refund.setStatus("REQUESTED");
        return refundRepository.save(refund);
    }

    @Transactional
    public Refund processRefund(Long adminUserId, Long refundId, boolean approve) {
        Refund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Refund not found"));
        refund.setProcessedByAdminId(adminUserId);
        refund.setProcessedAt(Instant.now());
        if (approve) {
            refund.setStatus("PROCESSED");
            refund.setGatewayRefundId("RFND-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
            transactionRepository.findById(refund.getTransactionId()).ifPresent(t -> {
                t.setStatus("REFUNDED");
                transactionRepository.save(t);
            });
        } else {
            refund.setStatus("FAILED");
        }
        auditLogService.log("REFUND_PROCESSED", "REFUND", refundId, "Status: " + refund.getStatus());
        return refundRepository.save(refund);
    }

    public SubscriptionPlan getEffectivePlanForUser(Long userId) {
        var activeSub = userSubscriptionRepository
                .findFirstByUserIdAndStatusOrderByCurrentPeriodEndDesc(userId, "ACTIVE");
        if (activeSub.isPresent() && activeSub.get().getCurrentPeriodEnd().isAfter(Instant.now())) {
            return planRepository.findById(activeSub.get().getPlanId()).orElseGet(this::freePlanFallback);
        }
        return freePlanFallback();
    }

    private SubscriptionPlan freePlanFallback() {
        return planRepository.findByCode("FREE").orElseGet(() -> {
            SubscriptionPlan p = new SubscriptionPlan();
            p.setCode("FREE");
            p.setName("Free Tier");
            p.setTierLevel("FREE");
            p.setBillingCycle("FREE");
            p.setPriceInr(BigDecimal.ZERO);
            p.setMaxResolution("SD");
            p.setMaxConcurrentStreams(1);
            p.setIncludesPremiumExclusive(false);
            return p;
        });
    }

    private PaymentTransaction recordSuccessfulTransaction(Long userId,
                                                           String orderType,
                                                           Long referenceId,
                                                           String paymentMethod,
                                                           BigDecimal baseAmount) {
        BigDecimal gstRate = BigDecimal.valueOf(properties.getPayments().getGstRatePercent())
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        BigDecimal gstAmount = baseAmount.multiply(gstRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = baseAmount.add(gstAmount).setScale(2, RoundingMode.HALF_UP);

        PaymentTransaction txn = new PaymentTransaction();
        txn.setUserId(userId);
        txn.setOrderType(orderType);
        txn.setReferenceId(referenceId);
        txn.setGatewayOrderId("ORD-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        txn.setGatewayPaymentId("PAY-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        txn.setPaymentMethod(paymentMethod == null || paymentMethod.isBlank() ? "UPI" : paymentMethod.toUpperCase());
        txn.setBaseAmountInr(baseAmount.setScale(2, RoundingMode.HALF_UP));
        txn.setGstAmountInr(gstAmount);
        txn.setTotalAmountInr(total);
        txn.setCurrency("INR");
        txn.setStatus("SUCCESS");
        txn.setGstInvoiceNumber("SENOX-GST-" + Year.now().getValue() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        txn.setInvoiceIssuedAt(Instant.now());
        return transactionRepository.save(txn);
    }
}
