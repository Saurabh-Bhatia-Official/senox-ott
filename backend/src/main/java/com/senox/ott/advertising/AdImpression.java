package com.senox.ott.advertising;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "ad_impressions")
public class AdImpression {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;
    @Column(name = "creative_id", nullable = false)
    private Long creativeId;
    @Column(name = "viewer_user_id")
    private Long viewerUserId;
    @Column(name = "content_title_id")
    private Long contentTitleId;
    @Column(name = "event_type", nullable = false)
    private String eventType;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCampaignId() { return campaignId; }
    public void setCampaignId(Long campaignId) { this.campaignId = campaignId; }
    public Long getCreativeId() { return creativeId; }
    public void setCreativeId(Long creativeId) { this.creativeId = creativeId; }
    public Long getViewerUserId() { return viewerUserId; }
    public void setViewerUserId(Long viewerUserId) { this.viewerUserId = viewerUserId; }
    public Long getContentTitleId() { return contentTitleId; }
    public void setContentTitleId(Long contentTitleId) { this.contentTitleId = contentTitleId; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
