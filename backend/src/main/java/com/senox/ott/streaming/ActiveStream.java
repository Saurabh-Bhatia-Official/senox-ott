package com.senox.ott.streaming;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "active_streams")
public class ActiveStream {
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
    @Column(name = "stream_token_id", nullable = false, unique = true)
    private String streamTokenId;
    @Column(name = "device_id", nullable = false)
    private String deviceId;
    @Column(name = "started_at", nullable = false)
    private Instant startedAt = Instant.now();
    @Column(name = "last_heartbeat_at", nullable = false)
    private Instant lastHeartbeatAt = Instant.now();
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
    @Column(nullable = false)
    private boolean active = true;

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
    public String getStreamTokenId() { return streamTokenId; }
    public void setStreamTokenId(String streamTokenId) { this.streamTokenId = streamTokenId; }
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getLastHeartbeatAt() { return lastHeartbeatAt; }
    public void setLastHeartbeatAt(Instant lastHeartbeatAt) { this.lastHeartbeatAt = lastHeartbeatAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
