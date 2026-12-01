package com.senox.ott.payment;

import com.senox.ott.common.ApiResponse;
import com.senox.ott.config.SecurityUser;
import com.senox.ott.subscription.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class SubscriptionPaymentController {

    private final SubscriptionPlanRepository planRepository;
    private final CouponRepository couponRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final EMandateRepository mandateRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final RefundRepository refundRepository;
    private final ContentPurchaseRepository purchaseRepository;
    private final SubscriptionPaymentService paymentService;

    public SubscriptionPaymentController(SubscriptionPlanRepository planRepository,
                                         CouponRepository couponRepository,
                                         UserSubscriptionRepository userSubscriptionRepository,
                                         EMandateRepository mandateRepository,
                                         PaymentTransactionRepository transactionRepository,
                                         RefundRepository refundRepository,
                                         ContentPurchaseRepository purchaseRepository,
                                         SubscriptionPaymentService paymentService) {
        this.planRepository = planRepository;
        this.couponRepository = couponRepository;
        this.userSubscriptionRepository = userSubscriptionRepository;
        this.mandateRepository = mandateRepository;
        this.transactionRepository = transactionRepository;
        this.refundRepository = refundRepository;
        this.purchaseRepository = purchaseRepository;
        this.paymentService = paymentService;
    }

    public record SubscribeRequest(@NotNull Long planId, String paymentMethod, String couponCode, boolean autoRenew) {}
    public record ContentCheckoutRequest(@NotNull Long contentTitleId, @NotBlank String purchaseType, String paymentMethod) {}
    public record RefundRequestDto(@NotNull Long transactionId, @NotBlank String reason) {}
    public record CreatePlanRequest(@NotBlank String code, @NotBlank String name, String description,
                                    @NotBlank String tierLevel, @NotBlank String billingCycle,
                                    @NotNull BigDecimal priceInr, @NotBlank String maxResolution,
                                    int maxConcurrentStreams, boolean includesPremiumExclusive, int trialDays) {}
    public record CreateCouponRequest(@NotBlank String code, @NotBlank String discountType,
                                      @NotNull BigDecimal discountValue, Integer maxRedemptions,
                                      Instant validFrom, Instant validUntil) {}

    @GetMapping("/plans")
    public ApiResponse<List<SubscriptionPlan>> listPlans() {
        return ApiResponse.ok(planRepository.findByActiveTrueOrderByPriceInrAsc());
    }

    @PostMapping("/subscriptions/checkout")
    public ApiResponse<Map<String, Object>> subscribe(@AuthenticationPrincipal SecurityUser principal,
                                                      @Valid @RequestBody SubscribeRequest req) {
        return ApiResponse.ok("Subscription activated",
                paymentService.subscribe(principal.userId(), req.planId(), req.paymentMethod(), req.couponCode(), req.autoRenew()));
    }

    @PostMapping("/subscriptions/cancel")
    public ApiResponse<UserSubscription> cancelSubscription(@AuthenticationPrincipal SecurityUser principal) {
        return ApiResponse.ok("Subscription cancelled", paymentService.cancelSubscription(principal.userId()));
    }

    @GetMapping("/subscriptions/my")
    public ApiResponse<Map<String, Object>> mySubscription(@AuthenticationPrincipal SecurityUser principal) {
        return ApiResponse.ok(Map.of(
                "effectivePlan", paymentService.getEffectivePlanForUser(principal.userId()),
                "history", userSubscriptionRepository.findByUserIdOrderByCreatedAtDesc(principal.userId()),
                "mandates", mandateRepository.findByUserIdOrderByCreatedAtDesc(principal.userId())
        ));
    }

    @PostMapping("/payments/content-checkout")
    public ApiResponse<Map<String, Object>> purchaseContent(@AuthenticationPrincipal SecurityUser principal,
                                                            @Valid @RequestBody ContentCheckoutRequest req) {
        return ApiResponse.ok("Purchase successful",
                paymentService.purchaseContent(principal.userId(), req.contentTitleId(), req.purchaseType(), req.paymentMethod()));
    }

    @GetMapping("/payments/transactions")
    public ApiResponse<List<PaymentTransaction>> myTransactions(@AuthenticationPrincipal SecurityUser principal) {
        return ApiResponse.ok(transactionRepository.findByUserIdOrderByCreatedAtDesc(principal.userId()));
    }

    @GetMapping("/payments/purchases")
    public ApiResponse<List<ContentPurchase>> myPurchases(@AuthenticationPrincipal SecurityUser principal) {
        return ApiResponse.ok(purchaseRepository.findByUserIdOrderByCreatedAtDesc(principal.userId()));
    }

    @PostMapping("/payments/refunds")
    public ApiResponse<Refund> requestRefund(@AuthenticationPrincipal SecurityUser principal,
                                             @Valid @RequestBody RefundRequestDto req) {
        return ApiResponse.ok("Refund requested", paymentService.requestRefund(principal.userId(), req.transactionId(), req.reason()));
    }

    @PostMapping("/payments/webhook")
    public ApiResponse<String> paymentWebhook(@RequestBody Map<String, Object> payload) {
        return ApiResponse.ok("Webhook acknowledged", String.valueOf(payload.getOrDefault("event", "ok")));
    }

    @PostMapping("/admin/plans")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER','MARKETING_MANAGER')")
    public ApiResponse<SubscriptionPlan> createPlan(@Valid @RequestBody CreatePlanRequest req) {
        SubscriptionPlan plan = new SubscriptionPlan();
        plan.setCode(req.code().trim().toUpperCase());
        plan.setName(req.name().trim());
        plan.setDescription(req.description());
        plan.setTierLevel(req.tierLevel().toUpperCase());
        plan.setBillingCycle(req.billingCycle().toUpperCase());
        plan.setPriceInr(req.priceInr());
        plan.setMaxResolution(req.maxResolution().toUpperCase());
        plan.setMaxConcurrentStreams(Math.max(1, req.maxConcurrentStreams()));
        plan.setIncludesPremiumExclusive(req.includesPremiumExclusive());
        plan.setTrialDays(Math.max(0, req.trialDays()));
        return ApiResponse.ok("Plan created", planRepository.save(plan));
    }

    @PostMapping("/admin/coupons")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MARKETING_MANAGER','FINANCE_MANAGER')")
    public ApiResponse<Coupon> createCoupon(@Valid @RequestBody CreateCouponRequest req) {
        Coupon coupon = new Coupon();
        coupon.setCode(req.code().trim().toUpperCase());
        coupon.setDiscountType(req.discountType().toUpperCase());
        coupon.setDiscountValue(req.discountValue());
        coupon.setMaxRedemptions(req.maxRedemptions());
        coupon.setValidFrom(req.validFrom());
        coupon.setValidUntil(req.validUntil());
        return ApiResponse.ok("Coupon created", couponRepository.save(coupon));
    }

    @GetMapping("/admin/transactions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER')")
    public ApiResponse<List<PaymentTransaction>> allTransactions() {
        return ApiResponse.ok(transactionRepository.findAllByOrderByCreatedAtDesc());
    }

    @GetMapping("/admin/refunds")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER','SUPPORT_AGENT')")
    public ApiResponse<List<Refund>> allRefunds() {
        return ApiResponse.ok(refundRepository.findAllByOrderByCreatedAtDesc());
    }

    @PostMapping("/admin/refunds/{refundId}/process")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER')")
    public ApiResponse<Refund> processRefund(@AuthenticationPrincipal SecurityUser admin,
                                             @PathVariable Long refundId,
                                             @RequestParam boolean approve) {
        return ApiResponse.ok("Refund updated", paymentService.processRefund(admin.userId(), refundId, approve));
    }
}
