package com.senox.ott.streaming;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "playback_telemetry")
public class PlaybackTelemetry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id")
    private Long userId;
    @Column(name = "content_title_id", nullable = false)
    private Long contentTitleId;
    @Column(name = "start_time_ms")
    private Integer startTimeMs;
    @Column(name = "rebuffer_ms")
    private Integer rebufferMs = 0;
    @Column(name = "bitrate_kbps")
    private Integer bitrateKbps;
    private String resolution;
    @Column(name = "error_code")
    private String errorCode;
    @Column(name = "country_code")
    private String countryCode = "IN";
    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getContentTitleId() { return contentTitleId; }
    public void setContentTitleId(Long contentTitleId) { this.contentTitleId = contentTitleId; }
    public Integer getStartTimeMs() { return startTimeMs; }
    public void setStartTimeMs(Integer startTimeMs) { this.startTimeMs = startTimeMs; }
    public Integer getRebufferMs() { return rebufferMs; }
    public void setRebufferMs(Integer rebufferMs) { this.rebufferMs = rebufferMs; }
    public Integer getBitrateKbps() { return bitrateKbps; }
    public void setBitrateKbps(Integer bitrateKbps) { this.bitrateKbps = bitrateKbps; }
    public String getResolution() { return resolution; }
    public void setResolution(String resolution) { this.resolution = resolution; }
    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
    public String getCountryCode() { return countryCode; }
    public void setCountryCode(String countryCode) { this.countryCode = countryCode; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
