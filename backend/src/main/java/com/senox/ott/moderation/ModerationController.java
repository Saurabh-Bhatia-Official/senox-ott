package com.senox.ott.moderation;

import com.senox.ott.catalog.ContentTitle;
import com.senox.ott.catalog.ContentTitleRepository;
import com.senox.ott.common.ApiException;
import com.senox.ott.common.ApiResponse;
import com.senox.ott.common.AuditLogService;
import com.senox.ott.config.SecurityUser;
import com.senox.ott.creator.CreatorProfile;
import com.senox.ott.creator.CreatorProfileRepository;
import com.senox.ott.notification.NotificationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ModerationController {

    private final ContentTitleRepository contentRepository;
    private final ModerationDecisionRepository decisionRepository;
    private final CopyrightComplaintRepository complaintRepository;
    private final CreatorProfileRepository creatorRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    public ModerationController(ContentTitleRepository contentRepository,
                                ModerationDecisionRepository decisionRepository,
                                CopyrightComplaintRepository complaintRepository,
                                CreatorProfileRepository creatorRepository,
                                NotificationService notificationService,
                                AuditLogService auditLogService) {
        this.contentRepository = contentRepository;
        this.decisionRepository = decisionRepository;
        this.complaintRepository = complaintRepository;
        this.creatorRepository = creatorRepository;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    public record ModerateContentRequest(
            @NotBlank String decision,
            String reason,
            String notes,
            Boolean featured
    ) {}

    public record SubmitCopyrightComplaintRequest(
            @NotNull Long contentTitleId,
            @NotBlank String claimantName,
            @NotBlank @Email String claimantEmail,
            String claimantOrganization,
            @NotBlank String claimDetails,
            String evidenceUrl
    ) {}

    public record CounterNoticeRequest(@NotBlank String counterNoticeText) {}

    public record ResolveComplaintRequest(@NotBlank String status, boolean issueStrike) {}

    @GetMapping("/admin/moderation/queue")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CONTENT_MODERATOR','MARKETING_MANAGER')")
    public ApiResponse<List<ContentTitle>> moderationQueue() {
        return ApiResponse.ok(contentRepository.findByStatusInOrderByCreatedAtDesc(
                List.of("PENDING_REVIEW", "CHANGES_REQUESTED", "TAKEDOWN_DISABLED")));
    }

    @PostMapping("/admin/moderation/content/{contentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CONTENT_MODERATOR','MARKETING_MANAGER')")
    @Transactional
    public ApiResponse<ContentTitle> moderateContent(@AuthenticationPrincipal SecurityUser admin,
                                                     @PathVariable Long contentId,
                                                     @Valid @RequestBody ModerateContentRequest req) {
        ContentTitle title = contentRepository.findById(contentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Content not found"));

        String dec = req.decision().toUpperCase();
        Instant now = Instant.now();
        switch (dec) {
            case "APPROVED" -> {
                if (title.getScheduledPublishAt() != null && title.getScheduledPublishAt().isAfter(now)) {
                    title.setStatus("APPROVED");
                } else {
                    title.setStatus("PUBLISHED");
                    title.setPublishedAt(now);
                }
            }
            case "REJECTED" -> title.setStatus("REJECTED");
            case "CHANGES_REQUESTED" -> title.setStatus("CHANGES_REQUESTED");
            case "UNPUBLISHED" -> title.setStatus("DRAFT");
            case "TAKEDOWN" -> title.setStatus("TAKEDOWN_DISABLED");
            default -> throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported decision: " + dec);
        }
        if (req.featured() != null) {
            title.setFeatured(req.featured());
        }
        title.setModerationNotes(req.reason());
        ContentTitle saved = contentRepository.save(title);

        ModerationDecision md = new ModerationDecision();
        md.setContentTitleId(contentId);
        md.setModeratorUserId(admin.userId());
        md.setDecision(dec);
        md.setReason(req.reason());
        md.setNotes(req.notes());
        decisionRepository.save(md);

        creatorRepository.findById(title.getCreatorId()).ifPresent(c ->
                notificationService.sendInApp(c.getUserId(),
                        "Content Moderation: " + dec,
                        "Title '" + title.getTitle() + "' decision: " + dec
                                + (req.reason() != null ? " (" + req.reason() + ")" : "")));
        auditLogService.log("CONTENT_MODERATION", "CONTENT_TITLE", contentId, dec + ": " + req.reason());
        return ApiResponse.ok("Moderation recorded", saved);
    }

    @PostMapping("/copyright/complaints")
    @Transactional
    public ApiResponse<CopyrightComplaint> submitComplaint(@Valid @RequestBody SubmitCopyrightComplaintRequest req) {
        contentRepository.findById(req.contentTitleId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Content not found"));
        CopyrightComplaint cc = new CopyrightComplaint();
        cc.setContentTitleId(req.contentTitleId());
        cc.setClaimantName(req.claimantName().trim());
        cc.setClaimantEmail(req.claimantEmail().trim());
        cc.setClaimantOrganization(req.claimantOrganization());
        cc.setClaimDetails(req.claimDetails());
        cc.setEvidenceUrl(req.evidenceUrl());
        cc.setStatus("SUBMITTED");
        return ApiResponse.ok("Copyright takedown notice received", complaintRepository.save(cc));
    }

    @PostMapping("/creator/copyright/{complaintId}/counter-notice")
    @PreAuthorize("hasAnyRole('CREATOR','ADMIN')")
    public ApiResponse<CopyrightComplaint> submitCounterNotice(@AuthenticationPrincipal SecurityUser principal,
                                                               @PathVariable Long complaintId,
                                                               @Valid @RequestBody CounterNoticeRequest req) {
        CopyrightComplaint cc = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Complaint not found"));
        cc.setCounterNoticeText(req.counterNoticeText());
        cc.setStatus("COUNTER_NOTICE_SUBMITTED");
        auditLogService.log("COPYRIGHT_COUNTER_NOTICE", "COPYRIGHT_COMPLAINT", complaintId, "Counter-notice submitted");
        return ApiResponse.ok("Counter-notice recorded", complaintRepository.save(cc));
    }

    @GetMapping("/admin/copyright/complaints")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CONTENT_MODERATOR','SUPPORT_AGENT')")
    public ApiResponse<List<CopyrightComplaint>> listComplaints() {
        return ApiResponse.ok(complaintRepository.findAllByOrderByCreatedAtDesc());
    }

    @PostMapping("/admin/copyright/{complaintId}/resolve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CONTENT_MODERATOR')")
    @Transactional
    public ApiResponse<CopyrightComplaint> resolveComplaint(@AuthenticationPrincipal SecurityUser admin,
                                                            @PathVariable Long complaintId,
                                                            @Valid @RequestBody ResolveComplaintRequest req) {
        CopyrightComplaint cc = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Complaint not found"));
        cc.setStatus(req.status().toUpperCase());
        cc.setReviewedByAdminId(admin.userId());

        ContentTitle title = contentRepository.findById(cc.getContentTitleId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Content not found"));

        if ("TEMP_DISABLED".equalsIgnoreCase(cc.getStatus()) || "RESOLVED_UPHELD".equalsIgnoreCase(cc.getStatus())) {
            title.setStatus("TAKEDOWN_DISABLED");
            contentRepository.save(title);
        } else if ("RESOLVED_DISMISSED".equalsIgnoreCase(cc.getStatus())) {
            title.setStatus("PUBLISHED");
            contentRepository.save(title);
        }

        if (req.issueStrike() && !cc.isStrikeIssued()) {
            cc.setStrikeIssued(true);
            creatorRepository.findById(title.getCreatorId()).ifPresent(creator -> {
                creator.setStrikeCount(creator.getStrikeCount() + 1);
                if (creator.getStrikeCount() >= 3) {
                    creator.setSuspended(true);
                }
                creatorRepository.save(creator);
                notificationService.sendInApp(creator.getUserId(), "Copyright Strike Issued",
                        "Strike #" + creator.getStrikeCount() + " issued for '" + title.getTitle() + "'.");
            });
        }
        auditLogService.log("COPYRIGHT_RESOLVE", "COPYRIGHT_COMPLAINT", complaintId,
                "Status: " + cc.getStatus() + ", strike=" + req.issueStrike());
        return ApiResponse.ok("Complaint updated", complaintRepository.save(cc));
    }
}
