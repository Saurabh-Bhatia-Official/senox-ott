package com.senox.ott.moderation;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "copyright_complaints")
public class CopyrightComplaint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "content_title_id", nullable = false)
    private Long contentTitleId;
    @Column(name = "claimant_name", nullable = false)
    private String claimantName;
    @Column(name = "claimant_email", nullable = false)
    private String claimantEmail;
    @Column(name = "claimant_organization")
    private String claimantOrganization;
    @Column(name = "claim_details", nullable = false, columnDefinition = "TEXT")
    private String claimDetails;
    @Column(name = "evidence_url", columnDefinition = "TEXT")
    private String evidenceUrl;
    @Column(nullable = false)
    private String status = "SUBMITTED";
    @Column(name = "counter_notice_text", columnDefinition = "TEXT")
    private String counterNoticeText;
    @Column(name = "strike_issued", nullable = false)
    private boolean strikeIssued = false;
    @Column(name = "reviewed_by_admin_id")
    private Long reviewedByAdminId;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getContentTitleId() { return contentTitleId; }
    public void setContentTitleId(Long contentTitleId) { this.contentTitleId = contentTitleId; }
    public String getClaimantName() { return claimantName; }
    public void setClaimantName(String claimantName) { this.claimantName = claimantName; }
    public String getClaimantEmail() { return claimantEmail; }
    public void setClaimantEmail(String claimantEmail) { this.claimantEmail = claimantEmail; }
    public String getClaimantOrganization() { return claimantOrganization; }
    public void setClaimantOrganization(String claimantOrganization) { this.claimantOrganization = claimantOrganization; }
    public String getClaimDetails() { return claimDetails; }
    public void setClaimDetails(String claimDetails) { this.claimDetails = claimDetails; }
    public String getEvidenceUrl() { return evidenceUrl; }
    public void setEvidenceUrl(String evidenceUrl) { this.evidenceUrl = evidenceUrl; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCounterNoticeText() { return counterNoticeText; }
    public void setCounterNoticeText(String counterNoticeText) { this.counterNoticeText = counterNoticeText; }
    public boolean isStrikeIssued() { return strikeIssued; }
    public void setStrikeIssued(boolean strikeIssued) { this.strikeIssued = strikeIssued; }
    public Long getReviewedByAdminId() { return reviewedByAdminId; }
    public void setReviewedByAdminId(Long reviewedByAdminId) { this.reviewedByAdminId = reviewedByAdminId; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
