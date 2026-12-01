package com.senox.ott.catalog;

import com.senox.ott.user.AgeRating;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "content_titles")
public class ContentTitle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "creator_id", nullable = false)
    private Long creatorId;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "content_type", nullable = false)
    private String contentType;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "genre_id")
    private Long genreId;

    @Column(name = "primary_language_code", nullable = false)
    private String primaryLanguageCode = "en";

    private String tags;

    @Enumerated(EnumType.STRING)
    @Column(name = "age_rating", nullable = false)
    private AgeRating ageRating = AgeRating.U;

    @Column(nullable = false)
    private String status = "DRAFT";

    @Column(nullable = false)
    private boolean featured = false;

    @Column(name = "premium_exclusive", nullable = false)
    private boolean premiumExclusive = false;

    @Column(name = "ppv_enabled", nullable = false)
    private boolean ppvEnabled = false;

    @Column(name = "ppv_price_inr")
    private BigDecimal ppvPriceInr;

    @Column(name = "rental_enabled", nullable = false)
    private boolean rentalEnabled = false;

    @Column(name = "rental_price_inr")
    private BigDecimal rentalPriceInr;

    @Column(name = "rental_window_hours")
    private Integer rentalWindowHours = 48;

    @Column(name = "thumbnail_url", columnDefinition = "TEXT")
    private String thumbnailUrl;

    @Column(name = "thumbnail_imagekit_id")
    private String thumbnailImagekitId;

    @Column(name = "poster_url", columnDefinition = "TEXT")
    private String posterUrl;

    @Column(name = "trailer_url", columnDefinition = "TEXT")
    private String trailerUrl;

    @Column(name = "master_video_url", columnDefinition = "TEXT")
    private String masterVideoUrl;

    @Column(name = "master_imagekit_file_id")
    private String masterImagekitFileId;

    @Column(name = "hls_manifest_url", columnDefinition = "TEXT")
    private String hlsManifestUrl;

    @Column(name = "duration_seconds")
    private Integer durationSeconds = 0;

    @Column(name = "max_resolution", nullable = false)
    private String maxResolution = "FULL_HD";

    @Column(name = "allowed_territories", nullable = false)
    private String allowedTerritories = "IN";

    @Column(name = "license_start_at")
    private Instant licenseStartAt;

    @Column(name = "license_end_at")
    private Instant licenseEndAt;

    @Column(name = "scheduled_publish_at")
    private Instant scheduledPublishAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "rights_declared", nullable = false)
    private boolean rightsDeclared = false;

    @Column(name = "rights_declared_at")
    private Instant rightsDeclaredAt;

    @Column(name = "offline_download_enabled", nullable = false)
    private boolean offlineDownloadEnabled = false;

    @Column(name = "drm_required", nullable = false)
    private boolean drmRequired = false;

    @Column(name = "moderation_notes", columnDefinition = "TEXT")
    private String moderationNotes;

    @Column(name = "total_views", nullable = false)
    private long totalViews = 0L;

    @Column(name = "total_watch_seconds", nullable = false)
    private long totalWatchSeconds = 0L;

    @Column(name = "avg_rating", nullable = false)
    private BigDecimal avgRating = BigDecimal.ZERO;

    @Column(name = "rating_count", nullable = false)
    private int ratingCount = 0;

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
    public Long getCreatorId() { return creatorId; }
    public void setCreatorId(Long creatorId) { this.creatorId = creatorId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public Long getGenreId() { return genreId; }
    public void setGenreId(Long genreId) { this.genreId = genreId; }
    public String getPrimaryLanguageCode() { return primaryLanguageCode; }
    public void setPrimaryLanguageCode(String primaryLanguageCode) { this.primaryLanguageCode = primaryLanguageCode; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public AgeRating getAgeRating() { return ageRating; }
    public void setAgeRating(AgeRating ageRating) { this.ageRating = ageRating; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }
    public boolean isPremiumExclusive() { return premiumExclusive; }
    public void setPremiumExclusive(boolean premiumExclusive) { this.premiumExclusive = premiumExclusive; }
    public boolean isPpvEnabled() { return ppvEnabled; }
    public void setPpvEnabled(boolean ppvEnabled) { this.ppvEnabled = ppvEnabled; }
    public BigDecimal getPpvPriceInr() { return ppvPriceInr; }
    public void setPpvPriceInr(BigDecimal ppvPriceInr) { this.ppvPriceInr = ppvPriceInr; }
    public boolean isRentalEnabled() { return rentalEnabled; }
    public void setRentalEnabled(boolean rentalEnabled) { this.rentalEnabled = rentalEnabled; }
    public BigDecimal getRentalPriceInr() { return rentalPriceInr; }
    public void setRentalPriceInr(BigDecimal rentalPriceInr) { this.rentalPriceInr = rentalPriceInr; }
    public Integer getRentalWindowHours() { return rentalWindowHours; }
    public void setRentalWindowHours(Integer rentalWindowHours) { this.rentalWindowHours = rentalWindowHours; }
    public String getThumbnailUrl() { return thumbnailUrl; }
    public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }
    public String getThumbnailImagekitId() { return thumbnailImagekitId; }
    public void setThumbnailImagekitId(String thumbnailImagekitId) { this.thumbnailImagekitId = thumbnailImagekitId; }
    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }
    public String getTrailerUrl() { return trailerUrl; }
    public void setTrailerUrl(String trailerUrl) { this.trailerUrl = trailerUrl; }
    public String getMasterVideoUrl() { return masterVideoUrl; }
    public void setMasterVideoUrl(String masterVideoUrl) { this.masterVideoUrl = masterVideoUrl; }
    public String getMasterImagekitFileId() { return masterImagekitFileId; }
    public void setMasterImagekitFileId(String masterImagekitFileId) { this.masterImagekitFileId = masterImagekitFileId; }
    public String getHlsManifestUrl() { return hlsManifestUrl; }
    public void setHlsManifestUrl(String hlsManifestUrl) { this.hlsManifestUrl = hlsManifestUrl; }
    public Integer getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(Integer durationSeconds) { this.durationSeconds = durationSeconds; }
    public String getMaxResolution() { return maxResolution; }
    public void setMaxResolution(String maxResolution) { this.maxResolution = maxResolution; }
    public String getAllowedTerritories() { return allowedTerritories; }
    public void setAllowedTerritories(String allowedTerritories) { this.allowedTerritories = allowedTerritories; }
    public Instant getLicenseStartAt() { return licenseStartAt; }
    public void setLicenseStartAt(Instant licenseStartAt) { this.licenseStartAt = licenseStartAt; }
    public Instant getLicenseEndAt() { return licenseEndAt; }
    public void setLicenseEndAt(Instant licenseEndAt) { this.licenseEndAt = licenseEndAt; }
    public Instant getScheduledPublishAt() { return scheduledPublishAt; }
    public void setScheduledPublishAt(Instant scheduledPublishAt) { this.scheduledPublishAt = scheduledPublishAt; }
    public Instant getPublishedAt() { return publishedAt; }
    public void setPublishedAt(Instant publishedAt) { this.publishedAt = publishedAt; }
    public boolean isRightsDeclared() { return rightsDeclared; }
    public void setRightsDeclared(boolean rightsDeclared) { this.rightsDeclared = rightsDeclared; }
    public Instant getRightsDeclaredAt() { return rightsDeclaredAt; }
    public void setRightsDeclaredAt(Instant rightsDeclaredAt) { this.rightsDeclaredAt = rightsDeclaredAt; }
    public boolean isOfflineDownloadEnabled() { return offlineDownloadEnabled; }
    public void setOfflineDownloadEnabled(boolean offlineDownloadEnabled) { this.offlineDownloadEnabled = offlineDownloadEnabled; }
    public boolean isDrmRequired() { return drmRequired; }
    public void setDrmRequired(boolean drmRequired) { this.drmRequired = drmRequired; }
    public String getModerationNotes() { return moderationNotes; }
    public void setModerationNotes(String moderationNotes) { this.moderationNotes = moderationNotes; }
    public long getTotalViews() { return totalViews; }
    public void setTotalViews(long totalViews) { this.totalViews = totalViews; }
    public long getTotalWatchSeconds() { return totalWatchSeconds; }
    public void setTotalWatchSeconds(long totalWatchSeconds) { this.totalWatchSeconds = totalWatchSeconds; }
    public BigDecimal getAvgRating() { return avgRating; }
    public void setAvgRating(BigDecimal avgRating) { this.avgRating = avgRating; }
    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int ratingCount) { this.ratingCount = ratingCount; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
