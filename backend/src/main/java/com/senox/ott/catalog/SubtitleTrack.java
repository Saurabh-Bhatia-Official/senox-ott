package com.senox.ott.catalog;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "subtitle_tracks")
public class SubtitleTrack {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "content_title_id", nullable = false)
    private Long contentTitleId;
    @Column(name = "episode_id")
    private Long episodeId;
    @Column(name = "language_code", nullable = false)
    private String languageCode;
    @Column(name = "language_name", nullable = false)
    private String languageName;
    @Column(nullable = false)
    private String format = "WEBVTT";
    @Column(name = "file_url", nullable = false, columnDefinition = "TEXT")
    private String fileUrl;
    @Column(name = "imagekit_file_id")
    private String imagekitFileId;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getContentTitleId() { return contentTitleId; }
    public void setContentTitleId(Long contentTitleId) { this.contentTitleId = contentTitleId; }
    public Long getEpisodeId() { return episodeId; }
    public void setEpisodeId(Long episodeId) { this.episodeId = episodeId; }
    public String getLanguageCode() { return languageCode; }
    public void setLanguageCode(String languageCode) { this.languageCode = languageCode; }
    public String getLanguageName() { return languageName; }
    public void setLanguageName(String languageName) { this.languageName = languageName; }
    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }
    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public String getImagekitFileId() { return imagekitFileId; }
    public void setImagekitFileId(String imagekitFileId) { this.imagekitFileId = imagekitFileId; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
