package com.senox.ott.media;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "transcode_jobs")
public class TranscodeJob {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "content_title_id", nullable = false)
    private Long contentTitleId;
    @Column(name = "episode_id")
    private Long episodeId;
    @Column(name = "source_url", nullable = false, columnDefinition = "TEXT")
    private String sourceUrl;
    @Column(nullable = false)
    private String status = "QUEUED";
    @Column(name = "hls_ladder_json", columnDefinition = "TEXT")
    private String hlsLadderJson;
    @Column(name = "output_manifest_url", columnDefinition = "TEXT")
    private String outputManifestUrl;
    @Column(name = "started_at")
    private Instant startedAt;
    @Column(name = "completed_at")
    private Instant completedAt;
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getContentTitleId() { return contentTitleId; }
    public void setContentTitleId(Long contentTitleId) { this.contentTitleId = contentTitleId; }
    public Long getEpisodeId() { return episodeId; }
    public void setEpisodeId(Long episodeId) { this.episodeId = episodeId; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getHlsLadderJson() { return hlsLadderJson; }
    public void setHlsLadderJson(String hlsLadderJson) { this.hlsLadderJson = hlsLadderJson; }
    public String getOutputManifestUrl() { return outputManifestUrl; }
    public void setOutputManifestUrl(String outputManifestUrl) { this.outputManifestUrl = outputManifestUrl; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
