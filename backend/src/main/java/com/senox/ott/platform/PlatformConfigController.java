package com.senox.ott.platform;

import com.senox.ott.common.ApiResponse;
import com.senox.ott.common.AuditLogService;
import com.senox.ott.config.SecurityUser;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class PlatformConfigController {

    private final PlatformConfigRepository configRepository;
    private final AuditLogService auditLogService;

    public PlatformConfigController(PlatformConfigRepository configRepository, AuditLogService auditLogService) {
        this.configRepository = configRepository;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/platform/public")
    public ApiResponse<Map<String, String>> getPublicConfig() {
        Map<String, String> map = new LinkedHashMap<>();
        configRepository.findAll().forEach(c -> map.put(c.getConfigKey(), c.getConfigValue()));
        return ApiResponse.ok(map);
    }

    @PutMapping("/admin/platform/config")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<PlatformConfig> upsertConfig(
            @AuthenticationPrincipal SecurityUser admin,
            @RequestBody Map<String, String> body) {
        String key = body.get("configKey");
        String value = body.get("configValue");
        String desc = body.getOrDefault("description", "Updated via Admin Panel");
        PlatformConfig cfg = configRepository.findById(key).orElseGet(PlatformConfig::new);
        cfg.setConfigKey(key);
        cfg.setConfigValue(value);
        cfg.setDescription(desc);
        cfg.setUpdatedByAdminId(admin.userId());
        cfg.setUpdatedAt(Instant.now());
        PlatformConfig saved = configRepository.save(cfg);
        auditLogService.log("UPDATE_PLATFORM_CONFIG", "PLATFORM_CONFIG", key, value);
        return ApiResponse.ok("Platform configuration updated", saved);
    }
}
