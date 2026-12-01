package com.senox.ott.catalog;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "episodes")
public class Episode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "season_id", nullable = false)
    private Long seasonId;
    @Column(name = "content_title_id", nullable = false)
    private Long contentTitleId;
    @Column(name = "episode_number", nullable = false)
    private int episodeNumber;
    @Column(nullable = false)
    private String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(name = "duration_seconds")
    private Integer durationSeconds = 0;
    @Column(name = "thumbnail_url", columnDefinition = "TEXT")
    private String thumbnailUrl;
    @Column(name = "master_video_url", columnDefinition = "TEXT")
    private String masterVideoUrl;
    @Column(name = "hls_manifest_url", columnDefinition = "TEXT")
    private String hlsManifestUrl;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSeasonId() { return seasonId; }
    public void setSeasonId(Long seasonId) { this.seasonId = seasonId; }
    public Long getContentTitleId() { return contentTitleId; }
    public void setContentTitleId(Long contentTitleId) { this.contentTitleId = contentTitleId; }
    public int getEpisodeNumber() { return episodeNumber; }
    public void setEpisodeNumber(int episodeNumber) { this.episodeNumber = episodeNumber; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(Integer durationSeconds) { this.durationSeconds = durationSeconds; }
    public String getThumbnailUrl() { return thumbnailUrl; }
    public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }
    public String getMasterVideoUrl() { return masterVideoUrl; }
    public void setMasterVideoUrl(String masterVideoUrl) { this.masterVideoUrl = masterVideoUrl; }
    public String getHlsManifestUrl() { return hlsManifestUrl; }
    public void setHlsManifestUrl(String hlsManifestUrl) { this.hlsManifestUrl = hlsManifestUrl; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
