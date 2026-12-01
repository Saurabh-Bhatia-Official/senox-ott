package com.senox.ott.advertising;

import com.senox.ott.common.ApiException;
import com.senox.ott.common.ApiResponse;
import com.senox.ott.config.SecurityUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class AdvertisingController {

    private final AdvertiserAccountRepository advertiserRepository;
    private final AdCampaignRepository campaignRepository;
    private final AdCreativeRepository creativeRepository;
    private final AdImpressionRepository impressionRepository;

    public AdvertisingController(AdvertiserAccountRepository advertiserRepository,
                                 AdCampaignRepository campaignRepository,
                                 AdCreativeRepository creativeRepository,
                                 AdImpressionRepository impressionRepository) {
        this.advertiserRepository = advertiserRepository;
        this.campaignRepository = campaignRepository;
        this.creativeRepository = creativeRepository;
        this.impressionRepository = impressionRepository;
    }

    public record FundWalletRequest(@NotNull BigDecimal amountInr) {}
    public record CreateCampaignRequest(@NotBlank String name, @NotNull BigDecimal budgetInr,
                                        @NotNull BigDecimal cpmInr, int dailyFrequencyCap,
                                        Instant startAt, Instant endAt) {}
    public record CreateCreativeRequest(@NotNull Long campaignId, @NotBlank String title,
                                        @NotBlank String placement, @NotBlank String videoUrl,
                                        @NotBlank String clickThroughUrl, int durationSeconds,
                                        int skipAfterSeconds) {}
    public record TrackImpressionRequest(@NotNull Long campaignId, @NotNull Long creativeId,
                                         Long contentTitleId, @NotBlank String eventType) {}

    @GetMapping("/advertiser/account")
    @PreAuthorize("hasAnyRole('ADVERTISER','ADMIN')")
    public ApiResponse<AdvertiserAccount> getAccount(@AuthenticationPrincipal SecurityUser principal) {
        return ApiResponse.ok(requireAdvertiser(principal.userId()));
    }

    @PostMapping("/advertiser/wallet/fund")
    @PreAuthorize("hasAnyRole('ADVERTISER','ADMIN')")
    public ApiResponse<AdvertiserAccount> fundWallet(@AuthenticationPrincipal SecurityUser principal,
                                                     @Valid @RequestBody FundWalletRequest req) {
        AdvertiserAccount acc = requireAdvertiser(principal.userId());
        acc.setWalletBalanceInr(acc.getWalletBalanceInr().add(req.amountInr()));
        return ApiResponse.ok("Wallet funded", advertiserRepository.save(acc));
    }

    @GetMapping("/advertiser/campaigns")
    @PreAuthorize("hasAnyRole('ADVERTISER','ADMIN')")
    public ApiResponse<List<AdCampaign>> myCampaigns(@AuthenticationPrincipal SecurityUser principal) {
        AdvertiserAccount acc = requireAdvertiser(principal.userId());
        return ApiResponse.ok(campaignRepository.findByAdvertiserIdOrderByCreatedAtDesc(acc.getId()));
    }

    @PostMapping("/advertiser/campaigns")
    @PreAuthorize("hasAnyRole('ADVERTISER','ADMIN')")
    public ApiResponse<AdCampaign> createCampaign(@AuthenticationPrincipal SecurityUser principal,
                                                  @Valid @RequestBody CreateCampaignRequest req) {
        AdvertiserAccount acc = requireAdvertiser(principal.userId());
        AdCampaign campaign = new AdCampaign();
        campaign.setAdvertiserId(acc.getId());
        campaign.setName(req.name().trim());
        campaign.setBudgetInr(req.budgetInr());
        campaign.setCpmInr(req.cpmInr());
        campaign.setDailyFrequencyCap(Math.max(1, req.dailyFrequencyCap()));
        campaign.setStartAt(req.startAt());
        campaign.setEndAt(req.endAt());
        campaign.setStatus(acc.isApproved() ? "ACTIVE" : "DRAFT");
        return ApiResponse.ok("Campaign created", campaignRepository.save(campaign));
    }

    @PostMapping("/advertiser/creatives")
    @PreAuthorize("hasAnyRole('ADVERTISER','ADMIN')")
    public ApiResponse<AdCreative> createCreative(@Valid @RequestBody CreateCreativeRequest req) {
        AdCreative creative = new AdCreative();
        creative.setCampaignId(req.campaignId());
        creative.setTitle(req.title().trim());
        creative.setPlacement(req.placement().toUpperCase());
        creative.setVideoUrl(req.videoUrl().trim());
        creative.setClickThroughUrl(req.clickThroughUrl().trim());
        creative.setDurationSeconds(Math.max(5, req.durationSeconds()));
        creative.setSkipAfterSeconds(Math.max(0, req.skipAfterSeconds()));
        return ApiResponse.ok("Creative created", creativeRepository.save(creative));
    }

    @GetMapping("/advertiser/reports")
    @PreAuthorize("hasAnyRole('ADVERTISER','ADMIN')")
    public ApiResponse<List<Map<String, Object>>> advertiserReports(@AuthenticationPrincipal SecurityUser principal) {
        AdvertiserAccount acc = requireAdvertiser(principal.userId());
        List<AdCampaign> campaigns = campaignRepository.findByAdvertiserIdOrderByCreatedAtDesc(acc.getId());
        List<Map<String, Object>> out = new ArrayList<>();
        for (AdCampaign c : campaigns) {
            long impressions = impressionRepository.countByCampaignIdAndEventType(c.getId(), "IMPRESSION");
            long clicks = impressionRepository.countByCampaignIdAndEventType(c.getId(), "CLICK");
            out.add(Map.of(
                    "campaign", c,
                    "impressions", impressions,
                    "clicks", clicks,
                    "creatives", creativeRepository.findByCampaignIdOrderByCreatedAtDesc(c.getId())
            ));
        }
        return ApiResponse.ok(out);
    }

    @GetMapping(value = "/ads/vast/{placement}", produces = MediaType.APPLICATION_XML_VALUE)
    public String serveVast(@PathVariable String placement,
                            @RequestParam(required = false) Long viewerUserId,
                            @RequestParam(required = false) Long contentTitleId) {
        List<AdCreative> creatives = creativeRepository.findByPlacementAndActiveTrue(placement.toUpperCase());
        Instant dayAgo = Instant.now().minus(24, ChronoUnit.HOURS);

        for (AdCreative creative : creatives) {
            AdCampaign campaign = campaignRepository.findById(creative.getCampaignId()).orElse(null);
            if (campaign == null || !"ACTIVE".equalsIgnoreCase(campaign.getStatus())) continue;
            if (campaign.getSpentInr().compareTo(campaign.getBudgetInr()) >= 0) continue;
            if (viewerUserId != null) {
                long recentViews = impressionRepository.countByCampaignIdAndViewerUserIdAndEventTypeAndCreatedAtAfter(
                        campaign.getId(), viewerUserId, "IMPRESSION", dayAgo);
                if (recentViews >= campaign.getDailyFrequencyCap()) continue;
            }
            return """
                    <?xml version="1.0" encoding="UTF-8"?>
                    <VAST version="4.0">
                      <Ad id="%d">
                        <InLine>
                          <AdSystem>Senox AdServer</AdSystem>
                          <AdTitle>%s</AdTitle>
                          <Creatives>
                            <Creative id="%d">
                              <Linear skipoffset="00:00:%02d">
                                <Duration>00:00:%02d</Duration>
                                <VideoClicks>
                                  <ClickThrough><![CDATA[%s]]></ClickThrough>
                                </VideoClicks>
                                <MediaFiles>
                                  <MediaFile delivery="progressive" type="video/mp4"><![CDATA[%s]]></MediaFile>
                                </MediaFiles>
                              </Linear>
                            </Creative>
                          </Creatives>
                        </InLine>
                      </Ad>
                    </VAST>
                    """.formatted(
                    campaign.getId(),
                    escapeXml(creative.getTitle()),
                    creative.getId(),
                    creative.getSkipAfterSeconds(),
                    creative.getDurationSeconds(),
                    creative.getClickThroughUrl(),
                    creative.getVideoUrl()
            );
        }
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?><VAST version=\"4.0\"/>";
    }

    @PostMapping("/ads/track")
    @Transactional
    public ApiResponse<AdImpression> trackAdEvent(@AuthenticationPrincipal SecurityUser principal,
                                                  @Valid @RequestBody TrackImpressionRequest req) {
        AdImpression imp = new AdImpression();
        imp.setCampaignId(req.campaignId());
        imp.setCreativeId(req.creativeId());
        imp.setViewerUserId(principal == null ? null : principal.userId());
        imp.setContentTitleId(req.contentTitleId());
        imp.setEventType(req.eventType().toUpperCase());
        AdImpression saved = impressionRepository.save(imp);

        if ("IMPRESSION".equalsIgnoreCase(req.eventType())) {
            campaignRepository.findById(req.campaignId()).ifPresent(c -> {
                BigDecimal cost = c.getCpmInr().divide(BigDecimal.valueOf(1000), 4, RoundingMode.HALF_UP);
                c.setSpentInr(c.getSpentInr().add(cost).setScale(2, RoundingMode.HALF_UP));
                campaignRepository.save(c);
            });
        }
        return ApiResponse.ok(saved);
    }

    @PostMapping("/admin/advertisers/{advertiserId}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MARKETING_MANAGER')")
    public ApiResponse<AdvertiserAccount> approveAdvertiser(@PathVariable Long advertiserId,
                                                            @RequestParam boolean approve) {
        AdvertiserAccount acc = advertiserRepository.findById(advertiserId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Advertiser not found"));
        acc.setApproved(approve);
        return ApiResponse.ok("Advertiser updated", advertiserRepository.save(acc));
    }

    private AdvertiserAccount requireAdvertiser(Long userId) {
        return advertiserRepository.findByUserId(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Advertiser account not found"));
    }

    private String escapeXml(String input) {
        return input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
