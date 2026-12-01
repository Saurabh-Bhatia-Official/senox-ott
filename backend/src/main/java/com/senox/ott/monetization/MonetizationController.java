package com.senox.ott.monetization;

import com.senox.ott.catalog.ContentTitle;
import com.senox.ott.catalog.ContentTitleRepository;
import com.senox.ott.common.ApiException;
import com.senox.ott.common.ApiResponse;
import com.senox.ott.common.AuditLogService;
import com.senox.ott.config.SecurityUser;
import com.senox.ott.creator.CreatorProfile;
import com.senox.ott.creator.CreatorProfileRepository;
import com.senox.ott.notification.NotificationService;
import com.senox.ott.payment.PaymentTransaction;
import com.senox.ott.payment.PaymentTransactionRepository;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.YearMonth;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class MonetizationController {

    private final RevenueShareRuleRepository ruleRepository;
    private final CreatorEarningRepository earningRepository;
    private final PayoutRequestRepository payoutRepository;
    private final CreatorProfileRepository creatorRepository;
    private final ContentTitleRepository contentRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    public MonetizationController(RevenueShareRuleRepository ruleRepository,
                                  CreatorEarningRepository earningRepository,
                                  PayoutRequestRepository payoutRepository,
                                  CreatorProfileRepository creatorRepository,
                                  ContentTitleRepository contentRepository,
                                  PaymentTransactionRepository transactionRepository,
                                  NotificationService notificationService,
                                  AuditLogService auditLogService) {
        this.ruleRepository = ruleRepository;
        this.earningRepository = earningRepository;
        this.payoutRepository = payoutRepository;
        this.creatorRepository = creatorRepository;
        this.contentRepository = contentRepository;
        this.transactionRepository = transactionRepository;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    public record UpdateRuleRequest(
            @NotNull BigDecimal creatorPoolPercent,
            @NotNull BigDecimal platformCommissionPercent,
            @NotNull BigDecimal tdsPercent,
            @NotNull BigDecimal minPayoutThresholdInr
    ) {}

    public record RequestPayoutDto(@NotNull BigDecimal amountInr) {}

    public record ProcessPayoutDto(boolean approve, String bankReference, String rejectionReason) {}

    @GetMapping("/creator/monetization")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<Map<String, Object>> creatorMonetization(@AuthenticationPrincipal SecurityUser principal) {
        CreatorProfile creator = creatorRepository.findByUserId(principal.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Creator profile not found"));
        List<CreatorEarning> earnings = earningRepository.findByCreatorIdOrderByCreatedAtDesc(creator.getId());
        List<PayoutRequest> payouts = payoutRepository.findByCreatorIdOrderByRequestedAtDesc(creator.getId());
        RevenueShareRule activeRule = activeRule();

        BigDecimal totalNetEarned = earnings.stream()
                .map(CreatorEarning::getNetEarningInr)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalRequestedOrPaid = payouts.stream()
                .filter(p -> !"REJECTED".equalsIgnoreCase(p.getStatus()))
                .map(PayoutRequest::getAmountInr)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal availableBalance = totalNetEarned.subtract(totalRequestedOrPaid).max(BigDecimal.ZERO);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("activeRule", activeRule);
        out.put("availableBalanceInr", availableBalance);
        out.put("totalNetEarnedInr", totalNetEarned);
        out.put("earnings", earnings);
        out.put("payoutRequests", payouts);
        out.put("kycStatus", creator.getKycStatus());
        out.put("bankVerified", creator.isBankVerified());
        return ApiResponse.ok(out);
    }

    @PostMapping("/creator/payouts")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    @Transactional
    public ApiResponse<PayoutRequest> requestPayout(@AuthenticationPrincipal SecurityUser principal,
                                                    @RequestBody RequestPayoutDto req) {
        CreatorProfile creator = creatorRepository.findByUserId(principal.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Creator profile not found"));
        if (!"VERIFIED".equalsIgnoreCase(creator.getKycStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "KYC must be verified before requesting a payout");
        }
        RevenueShareRule rule = activeRule();
        if (req.amountInr().compareTo(rule.getMinPayoutThresholdInr()) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Minimum payout threshold is INR " + rule.getMinPayoutThresholdInr());
        }

        BigDecimal tds = req.amountInr().multiply(rule.getTdsPercent())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal netPayable = req.amountInr().subtract(tds).max(BigDecimal.ZERO);

        PayoutRequest payout = new PayoutRequest();
        payout.setCreatorId(creator.getId());
        payout.setAmountInr(req.amountInr().setScale(2, RoundingMode.HALF_UP));
        payout.setTdsInr(tds);
        payout.setNetPayableInr(netPayable);
        payout.setStatus("PENDING");
        PayoutRequest saved = payoutRepository.save(payout);
        auditLogService.log("CREATOR_PAYOUT_REQUEST", "PAYOUT_REQUEST", saved.getId(), "INR " + saved.getAmountInr());
        return ApiResponse.ok("Payout request submitted for Finance approval", saved);
    }

    @GetMapping("/admin/revenue-rules")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER')")
    public ApiResponse<List<RevenueShareRule>> listRules() {
        return ApiResponse.ok(ruleRepository.findAll());
    }

    @PostMapping("/admin/revenue-rules")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Transactional
    public ApiResponse<RevenueShareRule> updateRevenueRule(@AuthenticationPrincipal SecurityUser admin,
                                                           @RequestBody UpdateRuleRequest req) {
        ruleRepository.findAll().forEach(r -> {
            if (r.isActive()) {
                r.setActive(false);
                ruleRepository.save(r);
            }
        });
        int nextVersion = ruleRepository.findTopByOrderByVersionNumberDesc()
                .map(r -> r.getVersionNumber() + 1).orElse(1);

        RevenueShareRule rule = new RevenueShareRule();
        rule.setVersionNumber(nextVersion);
        rule.setCreatorPoolPercent(req.creatorPoolPercent());
        rule.setPlatformCommissionPercent(req.platformCommissionPercent());
        rule.setTdsPercent(req.tdsPercent());
        rule.setMinPayoutThresholdInr(req.minPayoutThresholdInr());
        rule.setActive(true);
        rule.setUpdatedByAdminId(admin.userId());
        RevenueShareRule saved = ruleRepository.save(rule);
        auditLogService.log("UPDATE_REVENUE_RULE", "REVENUE_SHARE_RULE", saved.getId(), "Version " + nextVersion);
        return ApiResponse.ok("Versioned revenue share rule saved", saved);
    }

    @PostMapping("/admin/monetization/calculate-period")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER')")
    @Transactional
    public ApiResponse<List<CreatorEarning>> calculatePeriodEarnings(
            @RequestParam(required = false) String periodKey) {
        String key = (periodKey == null || periodKey.isBlank()) ? YearMonth.now().toString() : periodKey;
        RevenueShareRule rule = activeRule();

        // Net subscription revenue after GST (baseAmountInr)
        BigDecimal netSubRevenue = transactionRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(t -> "SUCCESS".equalsIgnoreCase(t.getStatus()) && "SUBSCRIPTION".equalsIgnoreCase(t.getOrderType()))
                .map(PaymentTransaction::getBaseAmountInr)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal creatorPool = netSubRevenue.multiply(rule.getCreatorPoolPercent())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        Map<Long, Long> watchByCreator = new LinkedHashMap<>();
        long totalWatch = 0L;
        for (ContentTitle t : contentRepository.findAll()) {
            long ws = t.getTotalWatchSeconds();
            if (ws > 0) {
                watchByCreator.merge(t.getCreatorId(), ws, Long::sum);
                totalWatch += ws;
            }
        }

        List<CreatorEarning> generated = new ArrayList<>();
        if (totalWatch > 0) {
            for (var entry : watchByCreator.entrySet()) {
                Long creatorId = entry.getKey();
                long creatorWatch = entry.getValue();
                BigDecimal shareRatio = BigDecimal.valueOf(creatorWatch)
                        .divide(BigDecimal.valueOf(totalWatch), 6, RoundingMode.HALF_UP);
                BigDecimal gross = creatorPool.multiply(shareRatio).setScale(2, RoundingMode.HALF_UP);
                BigDecimal commission = gross.multiply(rule.getPlatformCommissionPercent())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                BigDecimal taxable = gross.subtract(commission).max(BigDecimal.ZERO);
                BigDecimal tds = taxable.multiply(rule.getTdsPercent())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                BigDecimal net = taxable.subtract(tds).max(BigDecimal.ZERO);

                CreatorEarning ce = earningRepository.findByCreatorIdAndPeriodKey(creatorId, key)
                        .orElseGet(CreatorEarning::new);
                ce.setCreatorId(creatorId);
                ce.setPeriodKey(key);
                ce.setTotalWatchSeconds(creatorWatch);
                ce.setPoolSharePercent(shareRatio.multiply(BigDecimal.valueOf(100)).setScale(4, RoundingMode.HALF_UP));
                ce.setGrossEarningInr(gross);
                ce.setPlatformCommissionInr(commission);
                ce.setTdsDeductedInr(tds);
                ce.setNetEarningInr(net);
                ce.setRuleVersion(rule.getVersionNumber());
                generated.add(earningRepository.save(ce));
            }
        }
        auditLogService.log("CALCULATE_CREATOR_EARNINGS", "CREATOR_EARNING", key, "Creators processed: " + generated.size());
        return ApiResponse.ok("Creator earnings computed for " + key, generated);
    }

    @GetMapping("/admin/payouts")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER')")
    public ApiResponse<List<PayoutRequest>> listAllPayouts() {
        return ApiResponse.ok(payoutRepository.findAllByOrderByRequestedAtDesc());
    }

    @PostMapping("/admin/payouts/{payoutId}/process")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER')")
    @Transactional
    public ApiResponse<PayoutRequest> processPayout(@AuthenticationPrincipal SecurityUser admin,
                                                    @PathVariable Long payoutId,
                                                    @RequestBody ProcessPayoutDto req) {
        PayoutRequest payout = payoutRepository.findById(payoutId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Payout request not found"));
        payout.setApprovedByAdminId(admin.userId());
        payout.setProcessedAt(Instant.now());
        if (req.approve()) {
            payout.setStatus("PAID");
            payout.setBankReference(req.bankReference() == null || req.bankReference().isBlank()
                    ? "NEFT-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase()
                    : req.bankReference());
        } else {
            payout.setStatus("REJECTED");
            payout.setRejectionReason(req.rejectionReason());
        }
        PayoutRequest saved = payoutRepository.save(payout);
        creatorRepository.findById(payout.getCreatorId()).ifPresent(c ->
                notificationService.sendInApp(c.getUserId(), "Payout " + saved.getStatus(),
                        "Your payout request #" + saved.getId() + " for INR " + saved.getNetPayableInr()
                                + " is " + saved.getStatus()));
        auditLogService.log("PROCESS_PAYOUT", "PAYOUT_REQUEST", payoutId, "Status: " + saved.getStatus());
        return ApiResponse.ok("Payout updated", saved);
    }

    private RevenueShareRule activeRule() {
        return ruleRepository.findFirstByActiveTrueOrderByVersionNumberDesc()
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "No active revenue share rule"));
    }
}
