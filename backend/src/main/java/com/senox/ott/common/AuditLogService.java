package com.senox.ott.common;

import com.senox.ott.config.SecurityUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String action, String resourceType, Object resourceId, String details) {
        AuditLog entry = new AuditLog();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof SecurityUser user) {
            entry.setActorUserId(user.userId());
            entry.setActorRole(user.role().name());
            entry.setActorSubRole(user.adminSubRole() == null ? null : user.adminSubRole().name());
        }
        entry.setAction(action);
        entry.setResourceType(resourceType);
        entry.setResourceId(resourceId == null ? null : String.valueOf(resourceId));
        entry.setDetails(details);
        auditLogRepository.save(entry);
    }

    public void logAsActor(Long userId, String role, String subRole, String action, String resourceType, Object resourceId, String details) {
        AuditLog entry = new AuditLog();
        entry.setActorUserId(userId);
        entry.setActorRole(role);
        entry.setActorSubRole(subRole);
        entry.setAction(action);
        entry.setResourceType(resourceType);
        entry.setResourceId(resourceId == null ? null : String.valueOf(resourceId));
        entry.setDetails(details);
        auditLogRepository.save(entry);
    }
}
