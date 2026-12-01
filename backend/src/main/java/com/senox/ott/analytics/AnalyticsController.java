package com.senox.ott.analytics;

import com.senox.ott.catalog.ContentTitle;
import com.senox.ott.catalog.ContentTitleRepository;
import com.senox.ott.common.ApiException;
import com.senox.ott.common.ApiResponse;
import com.senox.ott.config.SecurityUser;
import com.senox.ott.creator.CreatorProfile;
import com.senox.ott.creator.CreatorProfileRepository;
import com.senox.ott.payment.PaymentTransaction;
import com.senox.ott.payment.PaymentTransactionRepository;
import com.senox.ott.streaming.PlaybackTelemetry;
import com.senox.ott.streaming.PlaybackTelemetryRepository;
import com.senox.ott.streaming.WatchHistory;
import com.senox.ott.streaming.WatchHistoryRepository;
import com.senox.ott.subscription.UserSubscriptionRepository;
import com.senox.ott.user.Role;
import com.senox.ott.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class AnalyticsController {

    private final ContentTitleRepository contentRepository;
    private final CreatorProfileRepository creatorRepository;
    private final UserRepository userRepository;
    private final UserSubscriptionRepository subscriptionRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final PlaybackTelemetryRepository telemetryRepository;
    private final WatchHistoryRepository watchHistoryRepository;

    public AnalyticsController(ContentTitleRepository contentRepository,
                               CreatorProfileRepository creatorRepository,
                               UserRepository userRepository,
                               UserSubscriptionRepository subscriptionRepository,
                               PaymentTransactionRepository transactionRepository,
                               PlaybackTelemetryRepository telemetryRepository,
                               WatchHistoryRepository watchHistoryRepository) {
        this.contentRepository = contentRepository;
        this.creatorRepository = creatorRepository;
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.transactionRepository = transactionRepository;
        this.telemetryRepository = telemetryRepository;
        this.watchHistoryRepository = watchHistoryRepository;
    }

    @GetMapping("/recommendations")
    public ApiResponse<List<ContentTitle>> personalizedRecommendations(@AuthenticationPrincipal SecurityUser principal) {
        List<WatchHistory> history = watchHistoryRepository.findByUserIdOrderByLastWatchedAtDesc(principal.userId());
        Set<Long> watchedIds = new HashSet<>();
        Set<Long> preferredGenres = new HashSet<>();
        for (WatchHistory wh : history) {
            watchedIds.add(wh.getContentTitleId());
            contentRepository.findById(wh.getContentTitleId())
                    .map(ContentTitle::getGenreId)
                    .ifPresent(preferredGenres::add);
        }

        List<ContentTitle> published = contentRepository.findByStatusOrderByTotalViewsDesc("PUBLISHED");
        List<ContentTitle> recommended = published.stream()
                .filter(t -> !watchedIds.contains(t.getId()))
                .sorted((a, b) -> {
                    boolean aMatch = a.getGenreId() != null && preferredGenres.contains(a.getGenreId());
                    boolean bMatch = b.getGenreId() != null && preferredGenres.contains(b.getGenreId());
                    if (aMatch != bMatch) return Boolean.compare(bMatch, aMatch);
                    return Long.compare(b.getTotalViews(), a.getTotalViews());
                })
                .limit(12)
                .toList();
        return ApiResponse.ok(recommended);
    }

    @GetMapping("/creator/analytics")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<Map<String, Object>> creatorAnalytics(@AuthenticationPrincipal SecurityUser principal) {
        CreatorProfile creator = creatorRepository.findByUserId(principal.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Creator profile not found"));
        List<ContentTitle> titles = contentRepository.findByCreatorIdOrderByCreatedAtDesc(creator.getId());
        long views = titles.stream().mapToLong(ContentTitle::getTotalViews).sum();
        long watchSec = titles.stream().mapToLong(ContentTitle::getTotalWatchSeconds).sum();
        double avgRetention = titles.isEmpty() ? 0.0 :
                titles.stream().mapToDouble(t -> {
                    if (t.getDurationSeconds() == null || t.getDurationSeconds() <= 0 || t.getTotalViews() <= 0) return 0.0;
                    double avgSecPerView = (double) t.getTotalWatchSeconds() / t.getTotalViews();
                    return Math.min(100.0, (avgSecPerView / t.getDurationSeconds()) * 100.0);
                }).average().orElse(0.0);

        Map<String, Long> byLanguage = new LinkedHashMap<>();
        for (ContentTitle t : titles) {
            byLanguage.merge(t.getPrimaryLanguageCode(), t.getTotalViews(), Long::sum);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("totalViews", views);
        out.put("totalWatchHours", Math.round((watchSec / 3600.0) * 100.0) / 100.0);
        out.put("estimatedRetentionPercent", Math.round(avgRetention * 10.0) / 10.0);
        out.put("followers", creator.getTotalFollowers());
        out.put("viewsByLanguage", byLanguage);
        out.put("titles", titles);
        return ApiResponse.ok(out);
    }

    @GetMapping("/admin/analytics")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String, Object>> adminAnalytics() {
        List<PaymentTransaction> txns = transactionRepository.findAllByOrderByCreatedAtDesc();
        BigDecimal totalRevenue = txns.stream()
                .filter(t -> "SUCCESS".equalsIgnoreCase(t.getStatus()))
                .map(PaymentTransaction::getTotalAmountInr)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal mrr = txns.stream()
                .filter(t -> "SUCCESS".equalsIgnoreCase(t.getStatus()) && "SUBSCRIPTION".equalsIgnoreCase(t.getOrderType()))
                .map(PaymentTransaction::getBaseAmountInr)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long totalTxns = txns.size();
        long successTxns = txns.stream().filter(t -> "SUCCESS".equalsIgnoreCase(t.getStatus())).count();
        double paymentSuccessRate = totalTxns == 0 ? 100.0 : (successTxns * 100.0) / totalTxns;

        List<PlaybackTelemetry> telemetry = telemetryRepository.findAll();
        long errors = telemetry.stream().filter(t -> t.getErrorCode() != null && !t.getErrorCode().isBlank()).count();
        double playbackFailureRate = telemetry.isEmpty() ? 0.0 : (errors * 100.0) / telemetry.size();

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("registeredViewers", userRepository.countByRole(Role.VIEWER));
        out.put("registeredCreators", userRepository.countByRole(Role.CREATOR));
        out.put("verifiedCreators", creatorRepository.countByKycStatus("VERIFIED"));
        out.put("pendingKycCreators", creatorRepository.countByKycStatus("PENDING"));
        out.put("publishedTitles", contentRepository.countByStatus("PUBLISHED"));
        out.put("pendingModeration", contentRepository.countByStatus("PENDING_REVIEW"));
        out.put("activeSubscribers", subscriptionRepository.countByStatus("ACTIVE"));
        out.put("totalRevenueInr", totalRevenue);
        out.put("mrrInr", mrr);
        out.put("paymentSuccessRatePercent", Math.round(paymentSuccessRate * 100.0) / 100.0);
        out.put("playbackFailureRatePercent", Math.round(playbackFailureRate * 100.0) / 100.0);
        return ApiResponse.ok(out);
    }
}
