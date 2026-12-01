package com.senox.ott.streaming;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "watch_history")
public class WatchHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(name = "profile_id")
    private Long profileId;
    @Column(name = "content_title_id", nullable = false)
    private Long contentTitleId;
    @Column(name = "episode_id")
    private Long episodeId;
    @Column(name = "position_seconds", nullable = false)
    private int positionSeconds = 0;
    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds = 0;
    @Column(nullable = false)
    private boolean completed = false;
    @Column(name = "last_watched_at", nullable = false)
    private Instant lastWatchedAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getProfileId() { return profileId; }
    public void setProfileId(Long profileId) { this.profileId = profileId; }
    public Long getContentTitleId() { return contentTitleId; }
    public void setContentTitleId(Long contentTitleId) { this.contentTitleId = contentTitleId; }
    public Long getEpisodeId() { return episodeId; }
    public void setEpisodeId(Long episodeId) { this.episodeId = episodeId; }
    public int getPositionSeconds() { return positionSeconds; }
    public void setPositionSeconds(int positionSeconds) { this.positionSeconds = positionSeconds; }
    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public Instant getLastWatchedAt() { return lastWatchedAt; }
    public void setLastWatchedAt(Instant lastWatchedAt) { this.lastWatchedAt = lastWatchedAt; }
}
