package com.senox.ott.platform;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "platform_config")
public class PlatformConfig {
    @Id
    @Column(name = "config_key")
    private String configKey;

    @Column(name = "config_value", nullable = false, columnDefinition = "TEXT")
    private String configValue;

    private String description;

    @Column(name = "updated_by_admin_id")
    private Long updatedByAdminId;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public String getConfigKey() { return configKey; }
    public void setConfigKey(String configKey) { this.configKey = configKey; }
    public String getConfigValue() { return configValue; }
    public void setConfigValue(String configValue) { this.configValue = configValue; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getUpdatedByAdminId() { return updatedByAdminId; }
    public void setUpdatedByAdminId(Long updatedByAdminId) { this.updatedByAdminId = updatedByAdminId; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
