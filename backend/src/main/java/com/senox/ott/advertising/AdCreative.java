package com.senox.ott.advertising;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "ad_creatives")
public class AdCreative {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;
    @Column(nullable = false)
    private String title;
    @Column(nullable = false)
    private String placement;
    @Column(name = "video_url", nullable = false, columnDefinition = "TEXT")
    private String videoUrl;
    @Column(name = "click_through_url", nullable = false, columnDefinition = "TEXT")
    private String clickThroughUrl;
    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds;
    @Column(name = "skip_after_seconds", nullable = false)
    private int skipAfterSeconds = 5;
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCampaignId() { return campaignId; }
    public void setCampaignId(Long campaignId) { this.campaignId = campaignId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getPlacement() { return placement; }
    public void setPlacement(String placement) { this.placement = placement; }
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
    public String getClickThroughUrl() { return clickThroughUrl; }
    public void setClickThroughUrl(String clickThroughUrl) { this.clickThroughUrl = clickThroughUrl; }
    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }
    public int getSkipAfterSeconds() { return skipAfterSeconds; }
    public void setSkipAfterSeconds(int skipAfterSeconds) { this.skipAfterSeconds = skipAfterSeconds; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
