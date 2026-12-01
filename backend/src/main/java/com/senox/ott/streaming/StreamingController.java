package com.senox.ott.streaming;

import com.senox.ott.catalog.*;
import com.senox.ott.common.ApiException;
import com.senox.ott.common.ApiResponse;
import com.senox.ott.config.SecurityUser;
import com.senox.ott.media.ImageKitService;
import com.senox.ott.payment.ContentPurchase;
import com.senox.ott.payment.ContentPurchaseRepository;
import com.senox.ott.payment.SubscriptionPaymentService;
import com.senox.ott.subscription.SubscriptionPlan;
import com.senox.ott.user.AgeRating;
import com.senox.ott.user.ViewerProfile;
import com.senox.ott.user.ViewerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RestController
@RequestMapping("/api/v1/streaming")
public class StreamingController {

    private final ContentTitleRepository contentRepository;
    private final EpisodeRepository episodeRepository;
    private final SubtitleTrackRepository subtitleRepository;
    private final AudioTrackRepository audioRepository;
    private final ViewerProfileRepository profileRepository;
    private final ActiveStreamRepository activeStreamRepository;
    private final WatchHistoryRepository watchHistoryRepository;
    private final ContentPurchaseRepository purchaseRepository;
    private final PlaybackTelemetryRepository telemetryRepository;
    private final SubscriptionPaymentService paymentService;
    private final ImageKitService imageKitService;

    public StreamingController(ContentTitleRepository contentRepository,
                               EpisodeRepository episodeRepository,
                               SubtitleTrackRepository subtitleRepository,
                               AudioTrackRepository audioRepository,
                               ViewerProfileRepository profileRepository,
                               ActiveStreamRepository activeStreamRepository,
                               WatchHistoryRepository watchHistoryRepository,
                               ContentPurchaseRepository purchaseRepository,
                               PlaybackTelemetryRepository telemetryRepository,
                               SubscriptionPaymentService paymentService,
                               ImageKitService imageKitService) {
        this.contentRepository = contentRepository;
        this.episodeRepository = episodeRepository;
        this.subtitleRepository = subtitleRepository;
        this.audioRepository = audioRepository;
        this.profileRepository = profileRepository;
        this.activeStreamRepository = activeStreamRepository;
        this.watchHistoryRepository = watchHistoryRepository;
        this.purchaseRepository = purchaseRepository;
        this.telemetryRepository = telemetryRepository;
        this.paymentService = paymentService;
        this.imageKitService = imageKitService;
    }

    public record PlayRequest(
            Long contentTitleId,
            Long episodeId,
            Long profileId,
            String deviceId,
            String territory
    ) {}

    public record ProgressRequest(
            Long contentTitleId,
            Long episodeId,
            Long profileId,
            int positionSeconds,
            int durationSeconds,
            int deltaWatchedSeconds
    ) {}

    public record TelemetryRequest(
            Long contentTitleId,
            Integer startTimeMs,
            Integer rebufferMs,
            Integer bitrateKbps,
            String resolution,
            String errorCode,
            String countryCode
    ) {}

    @PostMapping("/authorize")
    @Transactional
    public ApiResponse<Map<String, Object>> authorizePlayback(@AuthenticationPrincipal SecurityUser principal,
                                                              @RequestBody PlayRequest req) {
        ContentTitle title = contentRepository.findById(req.contentTitleId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Content not found"));

        if (!"PUBLISHED".equalsIgnoreCase(title.getStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Content is not currently published");
        }

        Instant now = Instant.now();
        String territory = (req.territory() == null || req.territory().isBlank()) ? "IN" : req.territory().toUpperCase();
        String allowed = title.getAllowedTerritories() == null ? "IN" : title.getAllowedTerritories().toUpperCase();
        if (!allowed.contains("GLOBAL") && !allowed.contains(territory)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Content is not licensed in territory " + territory);
        }
        if ((title.getLicenseStartAt() != null && now.isBefore(title.getLicenseStartAt()))
                || (title.getLicenseEndAt() != null && now.isAfter(title.getLicenseEndAt()))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Content licensing window has expired or not started");
        }

        // Age-rating check against viewer profile
        if (req.profileId() != null) {
            ViewerProfile profile = profileRepository.findByIdAndUserId(req.profileId(), principal.userId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Profile not found"));
            AgeRating limit = profile.isKidsProfile() ? AgeRating.U7 : profile.getAgeLimit();
            if (!title.getAgeRating().isAllowedUnder(limit)) {
                throw new ApiException(HttpStatus.FORBIDDEN,
                        "Content rating " + title.getAgeRating() + " exceeds profile limit " + limit);
            }
        }

        SubscriptionPlan plan = paymentService.getEffectivePlanForUser(principal.userId());
        boolean hasDirectPurchase = hasValidPurchase(principal.userId(), title, now);

        if (title.isPremiumExclusive() && !plan.isIncludesPremiumExclusive() && !hasDirectPurchase) {
            throw new ApiException(HttpStatus.PAYMENT_REQUIRED,
                    "Premium subscription or title purchase required for Premium Exclusive content");
        }
        if ((title.isPpvEnabled() || title.isRentalEnabled()) && !plan.isIncludesPremiumExclusive() && !hasDirectPurchase) {
            throw new ApiException(HttpStatus.PAYMENT_REQUIRED,
                    "Purchase or rental required to watch this title");
        }

        // Concurrent stream limit enforcement
        String deviceId = (req.deviceId() == null || req.deviceId().isBlank()) ? "web-default" : req.deviceId();
        List<ActiveStream> activeStreams = activeStreamRepository
                .findByUserIdAndActiveTrueAndExpiresAtAfter(principal.userId(), now);
        long otherDevices = activeStreams.stream()
                .filter(s -> !s.getDeviceId().equals(deviceId))
                .count();
        if (otherDevices >= plan.getMaxConcurrentStreams()) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "Concurrent stream limit (" + plan.getMaxConcurrentStreams() + ") reached for plan " + plan.getName());
        }

        ActiveStream stream = activeStreamRepository
                .findByUserIdAndDeviceIdAndActiveTrue(principal.userId(), deviceId)
                .orElseGet(ActiveStream::new);
        stream.setUserId(principal.userId());
        stream.setProfileId(req.profileId());
        stream.setContentTitleId(title.getId());
        stream.setEpisodeId(req.episodeId());
        stream.setDeviceId(deviceId);
        if (stream.getStreamTokenId() == null) {
            stream.setStreamTokenId(UUID.randomUUID().toString());
        }
        stream.setLastHeartbeatAt(now);
        stream.setExpiresAt(now.plus(30, ChronoUnit.MINUTES));
        stream.setActive(true);
        activeStreamRepository.save(stream);

        String rawStreamUrl = title.getHlsManifestUrl() != null && !title.getHlsManifestUrl().isBlank()
                ? title.getHlsManifestUrl()
                : title.getMasterVideoUrl();
        if (req.episodeId() != null) {
            Episode ep = episodeRepository.findById(req.episodeId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Episode not found"));
            rawStreamUrl = ep.getHlsManifestUrl() != null && !ep.getHlsManifestUrl().isBlank()
                    ? ep.getHlsManifestUrl()
                    : ep.getMasterVideoUrl();
        }

        String signedUrl = imageKitService.signPlaybackUrl(rawStreamUrl, stream.getStreamTokenId());

        title.setTotalViews(title.getTotalViews() + 1);
        contentRepository.save(title);

        WatchHistory resume = watchHistoryRepository
                .findByUserIdAndContentTitleIdAndEpisodeId(principal.userId(), title.getId(), req.episodeId())
                .orElse(null);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("streamTokenId", stream.getStreamTokenId());
        out.put("signedStreamUrl", signedUrl);
        out.put("maxResolution", plan.getMaxResolution());
        out.put("maxConcurrentStreams", plan.getMaxConcurrentStreams());
        out.put("offlineDownloadAllowed", title.isOfflineDownloadEnabled() && "PREMIUM".equalsIgnoreCase(plan.getTierLevel()));
        out.put("resumePositionSeconds", resume == null ? 0 : resume.getPositionSeconds());
        out.put("subtitles", subtitleRepository.findByContentTitleId(title.getId()));
        out.put("audioTracks", audioRepository.findByContentTitleId(title.getId()));
        return ApiResponse.ok("Playback authorized", out);
    }

    @PostMapping("/heartbeat/{streamTokenId}")
    public ApiResponse<Void> heartbeat(@PathVariable String streamTokenId) {
        activeStreamRepository.findByStreamTokenIdAndActiveTrue(streamTokenId).ifPresent(s -> {
            s.setLastHeartbeatAt(Instant.now());
            s.setExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES));
            activeStreamRepository.save(s);
        });
        return ApiResponse.ok("Heartbeat updated", null);
    }

    @PostMapping("/stop/{streamTokenId}")
    public ApiResponse<Void> stopStream(@PathVariable String streamTokenId) {
        activeStreamRepository.findByStreamTokenIdAndActiveTrue(streamTokenId).ifPresent(s -> {
            s.setActive(false);
            activeStreamRepository.save(s);
        });
        return ApiResponse.ok("Stream closed", null);
    }

    @PostMapping("/progress")
    @Transactional
    public ApiResponse<WatchHistory> saveProgress(@AuthenticationPrincipal SecurityUser principal,
                                                  @RequestBody ProgressRequest req) {
        WatchHistory history = watchHistoryRepository
                .findByUserIdAndContentTitleIdAndEpisodeId(principal.userId(), req.contentTitleId(), req.episodeId())
                .orElseGet(WatchHistory::new);
        history.setUserId(principal.userId());
        history.setProfileId(req.profileId());
        history.setContentTitleId(req.contentTitleId());
        history.setEpisodeId(req.episodeId());
        history.setPositionSeconds(Math.max(0, req.positionSeconds()));
        history.setDurationSeconds(Math.max(0, req.durationSeconds()));
        history.setCompleted(req.durationSeconds() > 0 && req.positionSeconds() >= req.durationSeconds() * 0.9);
        history.setLastWatchedAt(Instant.now());
        WatchHistory saved = watchHistoryRepository.save(history);

        if (req.deltaWatchedSeconds() > 0) {
            contentRepository.findById(req.contentTitleId()).ifPresent(t -> {
                t.setTotalWatchSeconds(t.getTotalWatchSeconds() + req.deltaWatchedSeconds());
                contentRepository.save(t);
            });
        }
        return ApiResponse.ok(saved);
    }

    @GetMapping("/continue-watching")
    public ApiResponse<List<Map<String, Object>>> continueWatching(@AuthenticationPrincipal SecurityUser principal) {
        List<WatchHistory> list = watchHistoryRepository.findByUserIdOrderByLastWatchedAtDesc(principal.userId());
        List<Map<String, Object>> out = new ArrayList<>();
        for (WatchHistory wh : list) {
            contentRepository.findById(wh.getContentTitleId()).ifPresent(title -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("history", wh);
                item.put("title", title);
                out.add(item);
            });
        }
        return ApiResponse.ok(out);
    }

    @PostMapping("/telemetry")
    public ApiResponse<PlaybackTelemetry> recordTelemetry(@AuthenticationPrincipal SecurityUser principal,
                                                          @RequestBody TelemetryRequest req) {
        PlaybackTelemetry pt = new PlaybackTelemetry();
        pt.setUserId(principal == null ? null : principal.userId());
        pt.setContentTitleId(req.contentTitleId());
        pt.setStartTimeMs(req.startTimeMs());
        pt.setRebufferMs(req.rebufferMs());
        pt.setBitrateKbps(req.bitrateKbps());
        pt.setResolution(req.resolution());
        pt.setErrorCode(req.errorCode());
        pt.setCountryCode(req.countryCode() == null ? "IN" : req.countryCode());
        return ApiResponse.ok(telemetryRepository.save(pt));
    }

    private boolean hasValidPurchase(Long userId, ContentTitle title, Instant now) {
        List<ContentPurchase> purchases = purchaseRepository.findByUserIdAndContentTitleId(userId, title.getId());
        for (ContentPurchase cp : purchases) {
            if ("PPV".equalsIgnoreCase(cp.getPurchaseType())) {
                return true;
            }
            if ("RENTAL".equalsIgnoreCase(cp.getPurchaseType())) {
                if (cp.getFirstPlayedAt() == null) {
                    int windowHours = title.getRentalWindowHours() == null ? 48 : title.getRentalWindowHours();
                    cp.setFirstPlayedAt(now);
                    cp.setAccessExpiresAt(now.plus(windowHours, ChronoUnit.HOURS));
                    purchaseRepository.save(cp);
                    return true;
                }
                if (cp.getAccessExpiresAt() != null && cp.getAccessExpiresAt().isAfter(now)) {
                    return true;
                }
            }
        }
        return false;
    }
}
