package com.senox.ott.creator;

import com.senox.ott.catalog.*;
import com.senox.ott.common.ApiException;
import com.senox.ott.common.ApiResponse;
import com.senox.ott.common.AuditLogService;
import com.senox.ott.config.SecurityUser;
import com.senox.ott.media.ImageKitService;
import com.senox.ott.media.TranscodeJob;
import com.senox.ott.media.TranscodeJobRepository;
import com.senox.ott.user.AgeRating;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class CreatorController {

    private final CreatorProfileRepository creatorProfileRepository;
    private final CreatorFollowRepository followRepository;
    private final ContentTitleRepository contentRepository;
    private final SeasonRepository seasonRepository;
    private final EpisodeRepository episodeRepository;
    private final SubtitleTrackRepository subtitleRepository;
    private final AudioTrackRepository audioRepository;
    private final TranscodeJobRepository transcodeJobRepository;
    private final ImageKitService imageKitService;
    private final AuditLogService auditLogService;

    public CreatorController(CreatorProfileRepository creatorProfileRepository,
                             CreatorFollowRepository followRepository,
                             ContentTitleRepository contentRepository,
                             SeasonRepository seasonRepository,
                             EpisodeRepository episodeRepository,
                             SubtitleTrackRepository subtitleRepository,
                             AudioTrackRepository audioRepository,
                             TranscodeJobRepository transcodeJobRepository,
                             ImageKitService imageKitService,
                             AuditLogService auditLogService) {
        this.creatorProfileRepository = creatorProfileRepository;
        this.followRepository = followRepository;
        this.contentRepository = contentRepository;
        this.seasonRepository = seasonRepository;
        this.episodeRepository = episodeRepository;
        this.subtitleRepository = subtitleRepository;
        this.audioRepository = audioRepository;
        this.transcodeJobRepository = transcodeJobRepository;
        this.imageKitService = imageKitService;
        this.auditLogService = auditLogService;
    }

    public record KycSubmissionRequest(
            @NotBlank String panNumber,
            @NotBlank String bankAccountHolder,
            @NotBlank String bankAccountNumber,
            @NotBlank String bankIfsc,
            String gstNumber,
            @NotBlank String agreementVersion,
            boolean agreementAccepted
    ) {}

    public record UpdateChannelRequest(
            @NotBlank String channelName,
            String bannerUrl,
            String bio,
            String primaryLanguage
    ) {}

    public record UpsertContentRequest(
            @NotBlank String title,
            String description,
            @NotBlank String contentType,
            Long categoryId,
            Long genreId,
            String primaryLanguageCode,
            String tags,
            @NotNull AgeRating ageRating,
            boolean premiumExclusive,
            boolean ppvEnabled,
            BigDecimal ppvPriceInr,
            boolean rentalEnabled,
            BigDecimal rentalPriceInr,
            Integer rentalWindowHours,
            String thumbnailUrl,
            String thumbnailImagekitId,
            String posterUrl,
            String trailerUrl,
            String masterVideoUrl,
            String masterImagekitFileId,
            Integer durationSeconds,
            String maxResolution,
            String allowedTerritories,
            Instant licenseStartAt,
            Instant licenseEndAt,
            Instant scheduledPublishAt,
            boolean rightsDeclared,
            boolean submitForReview,
            boolean offlineDownloadEnabled,
            boolean drmRequired
    ) {}

    public record AddSeasonRequest(int seasonNumber, @NotBlank String title, String description) {}

    public record AddEpisodeRequest(
            @NotNull Long seasonId,
            int episodeNumber,
            @NotBlank String title,
            String description,
            Integer durationSeconds,
            String thumbnailUrl,
            @NotBlank String masterVideoUrl
    ) {}

    public record AddSubtitleRequest(
            Long episodeId,
            @NotBlank String languageCode,
            @NotBlank String languageName,
            String format,
            @NotBlank String fileUrl,
            String imagekitFileId
    ) {}

    public record AddAudioRequest(
            Long episodeId,
            @NotBlank String languageCode,
            @NotBlank String languageName,
            @NotBlank String fileUrl,
            boolean defaultTrack
    ) {}

    @GetMapping("/creator/profile")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<CreatorProfile> getMyProfile(@AuthenticationPrincipal SecurityUser principal) {
        return ApiResponse.ok(requireCreator(principal.userId()));
    }

    @PutMapping("/creator/profile")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<CreatorProfile> updateChannel(@AuthenticationPrincipal SecurityUser principal,
                                                     @Valid @RequestBody UpdateChannelRequest req) {
        CreatorProfile profile = requireCreator(principal.userId());
        profile.setChannelName(req.channelName().trim());
        if (req.bannerUrl() != null) profile.setBannerUrl(req.bannerUrl());
        if (req.bio() != null) profile.setBio(req.bio());
        if (req.primaryLanguage() != null) profile.setPrimaryLanguage(req.primaryLanguage());
        return ApiResponse.ok("Channel updated", creatorProfileRepository.save(profile));
    }

    @PostMapping("/creator/kyc")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    @Transactional
    public ApiResponse<CreatorProfile> submitKyc(@AuthenticationPrincipal SecurityUser principal,
                                                 @Valid @RequestBody KycSubmissionRequest req) {
        if (!req.agreementAccepted()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Creator agreement and content-rights declaration must be accepted");
        }
        CreatorProfile profile = requireCreator(principal.userId());
        profile.setPanNumber(req.panNumber().trim().toUpperCase());
        profile.setBankAccountHolder(req.bankAccountHolder().trim());
        String acct = req.bankAccountNumber().trim();
        String masked = acct.length() > 4 ? "XXXX" + acct.substring(acct.length() - 4) : acct;
        profile.setBankAccountNumberMasked(masked);
        profile.setBankIfsc(req.bankIfsc().trim().toUpperCase());
        profile.setGstNumber(req.gstNumber() == null ? null : req.gstNumber().trim().toUpperCase());
        profile.setKycStatus("PENDING");
        profile.setKycRejectionReason(null);
        profile.setAgreementVersion(req.agreementVersion());
        profile.setAgreementAcceptedAt(Instant.now());
        CreatorProfile saved = creatorProfileRepository.save(profile);
        auditLogService.log("CREATOR_KYC_SUBMITTED", "CREATOR_PROFILE", saved.getId(), "PAN & Bank details submitted");
        return ApiResponse.ok("KYC submitted for verification", saved);
    }

    @GetMapping("/creator/dashboard")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<Map<String, Object>> creatorDashboard(@AuthenticationPrincipal SecurityUser principal) {
        CreatorProfile creator = requireCreator(principal.userId());
        List<ContentTitle> titles = contentRepository.findByCreatorIdOrderByCreatedAtDesc(creator.getId());
        long published = titles.stream().filter(t -> "PUBLISHED".equals(t.getStatus())).count();
        long drafts = titles.stream().filter(t -> "DRAFT".equals(t.getStatus())).count();
        long pending = titles.stream().filter(t -> "PENDING_REVIEW".equals(t.getStatus())).count();
        long rejected = titles.stream().filter(t -> "REJECTED".equals(t.getStatus())).count();
        long totalViews = titles.stream().mapToLong(ContentTitle::getTotalViews).sum();
        long totalWatchSeconds = titles.stream().mapToLong(ContentTitle::getTotalWatchSeconds).sum();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("creator", creator);
        data.put("totalUploaded", titles.size());
        data.put("publishedCount", published);
        data.put("draftCount", drafts);
        data.put("pendingCount", pending);
        data.put("rejectedCount", rejected);
        data.put("totalViews", totalViews);
        data.put("totalWatchSeconds", totalWatchSeconds);
        data.put("followers", creator.getTotalFollowers());
        data.put("topContent", titles.stream().sorted((a, b) -> Long.compare(b.getTotalViews(), a.getTotalViews())).limit(5).toList());
        data.put("recentContent", titles.stream().limit(10).toList());
        return ApiResponse.ok(data);
    }

    @GetMapping("/creator/content")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<List<ContentTitle>> listMyContent(@AuthenticationPrincipal SecurityUser principal) {
        CreatorProfile creator = requireCreator(principal.userId());
        return ApiResponse.ok(contentRepository.findByCreatorIdOrderByCreatedAtDesc(creator.getId()));
    }

    @PostMapping("/creator/content")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    @Transactional
    public ApiResponse<ContentTitle> createContent(@AuthenticationPrincipal SecurityUser principal,
                                                   @Valid @RequestBody UpsertContentRequest req) {
        CreatorProfile creator = requireCreator(principal.userId());
        if (creator.isSuspended()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Creator account is suspended");
        }
        if (req.submitForReview() && !req.rightsDeclared()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Content rights ownership declaration is mandatory before submission");
        }

        ContentTitle title = new ContentTitle();
        title.setCreatorId(creator.getId());
        applyContentFields(title, req);
        if (req.masterVideoUrl() != null && !req.masterVideoUrl().isBlank()) {
            title.setHlsManifestUrl(imageKitService.buildHlsManifestFromMaster(req.masterVideoUrl()));
        }
        title.setStatus(req.submitForReview() ? "PENDING_REVIEW" : "DRAFT");
        ContentTitle saved = contentRepository.save(title);

        if (saved.getMasterVideoUrl() != null && !saved.getMasterVideoUrl().isBlank()) {
            createHlsTranscodeJob(saved.getId(), null, saved.getMasterVideoUrl(), saved.getHlsManifestUrl());
        }
        auditLogService.log("CREATOR_CONTENT_CREATE", "CONTENT_TITLE", saved.getId(), "Status: " + saved.getStatus());
        return ApiResponse.ok("Content saved", saved);
    }

    @PutMapping("/creator/content/{id}")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    @Transactional
    public ApiResponse<ContentTitle> updateContent(@AuthenticationPrincipal SecurityUser principal,
                                                   @PathVariable Long id,
                                                   @Valid @RequestBody UpsertContentRequest req) {
        CreatorProfile creator = requireCreator(principal.userId());
        ContentTitle title = contentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Content not found"));
        if (!title.getCreatorId().equals(creator.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not authorized to edit this content");
        }
        applyContentFields(title, req);
        if (req.masterVideoUrl() != null && !req.masterVideoUrl().isBlank()) {
            title.setHlsManifestUrl(imageKitService.buildHlsManifestFromMaster(req.masterVideoUrl()));
        }
        if (req.submitForReview()) {
            if (!title.isRightsDeclared()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Content rights declaration is required");
            }
            title.setStatus("PENDING_REVIEW");
        }
        return ApiResponse.ok("Content updated", contentRepository.save(title));
    }

    @DeleteMapping("/creator/content/{id}")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<Void> deleteContent(@AuthenticationPrincipal SecurityUser principal, @PathVariable Long id) {
        CreatorProfile creator = requireCreator(principal.userId());
        ContentTitle title = contentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Content not found"));
        if (!title.getCreatorId().equals(creator.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not authorized to delete this content");
        }
        title.setStatus("ARCHIVED");
        contentRepository.save(title);
        return ApiResponse.ok("Content archived", null);
    }

    @PostMapping("/creator/content/{id}/seasons")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<Season> addSeason(@AuthenticationPrincipal SecurityUser principal,
                                         @PathVariable Long id,
                                         @Valid @RequestBody AddSeasonRequest req) {
        verifyOwnership(principal.userId(), id);
        Season season = new Season();
        season.setContentTitleId(id);
        season.setSeasonNumber(req.seasonNumber());
        season.setTitle(req.title().trim());
        season.setDescription(req.description());
        return ApiResponse.ok("Season added", seasonRepository.save(season));
    }

    @PostMapping("/creator/content/{id}/episodes")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    @Transactional
    public ApiResponse<Episode> addEpisode(@AuthenticationPrincipal SecurityUser principal,
                                           @PathVariable Long id,
                                           @Valid @RequestBody AddEpisodeRequest req) {
        verifyOwnership(principal.userId(), id);
        Episode ep = new Episode();
        ep.setContentTitleId(id);
        ep.setSeasonId(req.seasonId());
        ep.setEpisodeNumber(req.episodeNumber());
        ep.setTitle(req.title().trim());
        ep.setDescription(req.description());
        ep.setDurationSeconds(req.durationSeconds() == null ? 0 : req.durationSeconds());
        ep.setThumbnailUrl(req.thumbnailUrl());
        ep.setMasterVideoUrl(req.masterVideoUrl());
        ep.setHlsManifestUrl(imageKitService.buildHlsManifestFromMaster(req.masterVideoUrl()));
        Episode saved = episodeRepository.save(ep);
        createHlsTranscodeJob(id, saved.getId(), saved.getMasterVideoUrl(), saved.getHlsManifestUrl());
        return ApiResponse.ok("Episode added", saved);
    }

    @PostMapping("/creator/content/{id}/subtitles")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<SubtitleTrack> addSubtitle(@AuthenticationPrincipal SecurityUser principal,
                                                  @PathVariable Long id,
                                                  @Valid @RequestBody AddSubtitleRequest req) {
        verifyOwnership(principal.userId(), id);
        SubtitleTrack track = new SubtitleTrack();
        track.setContentTitleId(id);
        track.setEpisodeId(req.episodeId());
        track.setLanguageCode(req.languageCode());
        track.setLanguageName(req.languageName());
        track.setFormat(req.format() == null ? "WEBVTT" : req.format().toUpperCase());
        track.setFileUrl(req.fileUrl());
        track.setImagekitFileId(req.imagekitFileId());
        return ApiResponse.ok("Subtitle track added", subtitleRepository.save(track));
    }

    @PostMapping("/creator/content/{id}/audio-tracks")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<AudioTrack> addAudioTrack(@AuthenticationPrincipal SecurityUser principal,
                                                 @PathVariable Long id,
                                                 @Valid @RequestBody AddAudioRequest req) {
        verifyOwnership(principal.userId(), id);
        AudioTrack track = new AudioTrack();
        track.setContentTitleId(id);
        track.setEpisodeId(req.episodeId());
        track.setLanguageCode(req.languageCode());
        track.setLanguageName(req.languageName());
        track.setFileUrl(req.fileUrl());
        track.setDefaultTrack(req.defaultTrack());
        return ApiResponse.ok("Audio track added", audioRepository.save(track));
    }

    @GetMapping("/creator/content/{id}/transcode-jobs")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<List<TranscodeJob>> getTranscodeJobs(@PathVariable Long id) {
        return ApiResponse.ok(transcodeJobRepository.findByContentTitleIdOrderByCreatedAtDesc(id));
    }

    @PostMapping("/creators/{creatorId}/follow")
    @Transactional
    public ApiResponse<Map<String, Object>> toggleFollow(@AuthenticationPrincipal SecurityUser principal,
                                                         @PathVariable Long creatorId) {
        CreatorProfile creator = creatorProfileRepository.findById(creatorId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Creator not found"));
        var existing = followRepository.findByViewerUserIdAndCreatorId(principal.userId(), creatorId);
        boolean following;
        if (existing.isPresent()) {
            followRepository.delete(existing.get());
            creator.setTotalFollowers(Math.max(0, creator.getTotalFollowers() - 1));
            following = false;
        } else {
            CreatorFollow follow = new CreatorFollow();
            follow.setViewerUserId(principal.userId());
            follow.setCreatorId(creatorId);
            followRepository.save(follow);
            creator.setTotalFollowers(creator.getTotalFollowers() + 1);
            following = true;
        }
        creatorProfileRepository.save(creator);
        return ApiResponse.ok(Map.of("following", following, "totalFollowers", creator.getTotalFollowers()));
    }

    private CreatorProfile requireCreator(Long userId) {
        return creatorProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Creator profile not found"));
    }

    private void verifyOwnership(Long userId, Long contentId) {
        CreatorProfile creator = requireCreator(userId);
        ContentTitle title = contentRepository.findById(contentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Content not found"));
        if (!title.getCreatorId().equals(creator.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Not authorized");
        }
    }

    private void applyContentFields(ContentTitle title, UpsertContentRequest req) {
        title.setTitle(req.title().trim());
        title.setDescription(req.description());
        title.setContentType(req.contentType().toUpperCase());
        title.setCategoryId(req.categoryId());
        title.setGenreId(req.genreId());
        title.setPrimaryLanguageCode(req.primaryLanguageCode() == null ? "en" : req.primaryLanguageCode());
        title.setTags(req.tags());
        title.setAgeRating(req.ageRating());
        title.setPremiumExclusive(req.premiumExclusive());
        title.setPpvEnabled(req.ppvEnabled());
        title.setPpvPriceInr(req.ppvPriceInr());
        title.setRentalEnabled(req.rentalEnabled());
        title.setRentalPriceInr(req.rentalPriceInr());
        title.setRentalWindowHours(req.rentalWindowHours() == null ? 48 : req.rentalWindowHours());
        title.setThumbnailUrl(req.thumbnailUrl());
        title.setThumbnailImagekitId(req.thumbnailImagekitId());
        title.setPosterUrl(req.posterUrl());
        title.setTrailerUrl(req.trailerUrl());
        title.setMasterVideoUrl(req.masterVideoUrl());
        title.setMasterImagekitFileId(req.masterImagekitFileId());
        title.setDurationSeconds(req.durationSeconds() == null ? 0 : req.durationSeconds());
        title.setMaxResolution(req.maxResolution() == null ? "FULL_HD" : req.maxResolution());
        title.setAllowedTerritories(req.allowedTerritories() == null || req.allowedTerritories().isBlank() ? "IN" : req.allowedTerritories());
        title.setLicenseStartAt(req.licenseStartAt());
        title.setLicenseEndAt(req.licenseEndAt());
        title.setScheduledPublishAt(req.scheduledPublishAt());
        title.setOfflineDownloadEnabled(req.offlineDownloadEnabled());
        title.setDrmRequired(req.drmRequired());
        if (req.rightsDeclared() && !title.isRightsDeclared()) {
            title.setRightsDeclared(true);
            title.setRightsDeclaredAt(Instant.now());
        }
    }

    private void createHlsTranscodeJob(Long contentId, Long episodeId, String sourceUrl, String outputManifestUrl) {
        TranscodeJob job = new TranscodeJob();
        job.setContentTitleId(contentId);
        job.setEpisodeId(episodeId);
        job.setSourceUrl(sourceUrl);
        job.setStatus("COMPLETED");
        job.setHlsLadderJson("[{\"label\":\"360p\",\"bitrateKbps\":800},{\"label\":\"480p\",\"bitrateKbps\":1400},{\"label\":\"720p\",\"bitrateKbps\":2800},{\"label\":\"1080p\",\"bitrateKbps\":5000}]");
        job.setOutputManifestUrl(outputManifestUrl);
        job.setStartedAt(Instant.now());
        job.setCompletedAt(Instant.now());
        transcodeJobRepository.save(job);
    }
}
