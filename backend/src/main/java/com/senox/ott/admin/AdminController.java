package com.senox.ott.admin;

import com.senox.ott.advertising.AdvertiserAccount;
import com.senox.ott.advertising.AdvertiserAccountRepository;
import com.senox.ott.catalog.*;
import com.senox.ott.common.ApiException;
import com.senox.ott.common.ApiResponse;
import com.senox.ott.common.AuditLog;
import com.senox.ott.common.AuditLogRepository;
import com.senox.ott.common.AuditLogService;
import com.senox.ott.config.SecurityUser;
import com.senox.ott.creator.CreatorProfile;
import com.senox.ott.creator.CreatorProfileRepository;
import com.senox.ott.notification.NotificationService;
import com.senox.ott.user.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final CreatorProfileRepository creatorRepository;
    private final AdvertiserAccountRepository advertiserRepository;
    private final CategoryRepository categoryRepository;
    private final GenreRepository genreRepository;
    private final ContentLanguageRepository languageRepository;
    private final AuditLogRepository auditLogRepository;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    public AdminController(UserRepository userRepository,
                           CreatorProfileRepository creatorRepository,
                           AdvertiserAccountRepository advertiserRepository,
                           CategoryRepository categoryRepository,
                           GenreRepository genreRepository,
                           ContentLanguageRepository languageRepository,
                           AuditLogRepository auditLogRepository,
                           AuditLogService auditLogService,
                           NotificationService notificationService) {
        this.userRepository = userRepository;
        this.creatorRepository = creatorRepository;
        this.advertiserRepository = advertiserRepository;
        this.categoryRepository = categoryRepository;
        this.genreRepository = genreRepository;
        this.languageRepository = languageRepository;
        this.auditLogRepository = auditLogRepository;
        this.auditLogService = auditLogService;
        this.notificationService = notificationService;
    }

    public record VerifyKycRequest(boolean approve, String rejectionReason) {}
    public record UpdateUserStatusRequest(@NotBlank String status) {}
    public record CreateCategoryRequest(@NotBlank String name, @NotBlank String slug, int displayOrder) {}
    public record CreateGenreRequest(@NotBlank String name, @NotBlank String slug) {}
    public record CreateLanguageRequest(@NotBlank String code, @NotBlank String name, String nativeName) {}

    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SUPPORT_AGENT')")
    public ApiResponse<List<Map<String, Object>>> listUsers(@RequestParam(required = false) Role role) {
        List<User> list = role == null ? userRepository.findAll() : userRepository.findByRole(role);
        return ApiResponse.ok(list.stream().map(u -> Map.<String, Object>of(
                "id", u.getId(),
                "email", u.getEmail(),
                "mobile", u.getMobile() == null ? "" : u.getMobile(),
                "fullName", u.getFullName(),
                "role", u.getRole().name(),
                "adminSubRole", u.getAdminSubRole() == null ? "" : u.getAdminSubRole().name(),
                "status", u.getStatus(),
                "createdAt", u.getCreatedAt().toString()
        )).toList());
    }

    @PutMapping("/users/{userId}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SUPPORT_AGENT')")
    public ApiResponse<String> updateUserStatus(@PathVariable Long userId,
                                                @Valid @RequestBody UpdateUserStatusRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        user.setStatus(req.status().toUpperCase());
        userRepository.save(user);
        auditLogService.log("UPDATE_USER_STATUS", "USER", userId, "Status -> " + user.getStatus());
        return ApiResponse.ok("User status updated", user.getStatus());
    }

    @GetMapping("/creators")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CONTENT_MODERATOR','FINANCE_MANAGER','SUPPORT_AGENT')")
    public ApiResponse<List<CreatorProfile>> listCreators(@RequestParam(required = false) String kycStatus) {
        if (kycStatus != null && !kycStatus.isBlank()) {
            return ApiResponse.ok(creatorRepository.findByKycStatusOrderByCreatedAtDesc(kycStatus.toUpperCase()));
        }
        return ApiResponse.ok(creatorRepository.findAll());
    }

    @PostMapping("/creators/{creatorId}/verify-kyc")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER','CONTENT_MODERATOR')")
    @Transactional
    public ApiResponse<CreatorProfile> verifyCreatorKyc(@AuthenticationPrincipal SecurityUser admin,
                                                        @PathVariable Long creatorId,
                                                        @RequestBody VerifyKycRequest req) {
        CreatorProfile creator = creatorRepository.findById(creatorId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Creator not found"));
        if (req.approve()) {
            creator.setKycStatus("VERIFIED");
            creator.setBankVerified(true);
            creator.setKycRejectionReason(null);
        } else {
            creator.setKycStatus("REJECTED");
            creator.setKycRejectionReason(req.rejectionReason());
        }
        CreatorProfile saved = creatorRepository.save(creator);
        notificationService.sendInApp(creator.getUserId(),
                "KYC Status: " + saved.getKycStatus(),
                req.approve() ? "Your KYC and bank account have been verified."
                        : "KYC rejected: " + req.rejectionReason());
        auditLogService.log("VERIFY_CREATOR_KYC", "CREATOR_PROFILE", creatorId,
                "KYC -> " + saved.getKycStatus());
        return ApiResponse.ok("Creator KYC updated", saved);
    }

    @PostMapping("/creators/{creatorId}/suspend")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CONTENT_MODERATOR')")
    public ApiResponse<CreatorProfile> toggleCreatorSuspend(@PathVariable Long creatorId,
                                                            @RequestParam boolean suspended) {
        CreatorProfile creator = creatorRepository.findById(creatorId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Creator not found"));
        creator.setSuspended(suspended);
        auditLogService.log("CREATOR_SUSPEND_TOGGLE", "CREATOR_PROFILE", creatorId, "suspended=" + suspended);
        return ApiResponse.ok("Creator suspension updated", creatorRepository.save(creator));
    }

    @GetMapping("/advertisers")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MARKETING_MANAGER')")
    public ApiResponse<List<AdvertiserAccount>> listAdvertisers() {
        return ApiResponse.ok(advertiserRepository.findAll());
    }

    @PostMapping("/categories")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MARKETING_MANAGER','CONTENT_MODERATOR')")
    public ApiResponse<Category> addCategory(@Valid @RequestBody CreateCategoryRequest req) {
        Category c = new Category();
        c.setName(req.name().trim());
        c.setSlug(req.slug().trim().toLowerCase());
        c.setDisplayOrder(req.displayOrder());
        return ApiResponse.ok("Category created", categoryRepository.save(c));
    }

    @PostMapping("/genres")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MARKETING_MANAGER','CONTENT_MODERATOR')")
    public ApiResponse<Genre> addGenre(@Valid @RequestBody CreateGenreRequest req) {
        Genre g = new Genre();
        g.setName(req.name().trim());
        g.setSlug(req.slug().trim().toLowerCase());
        return ApiResponse.ok("Genre created", genreRepository.save(g));
    }

    @PostMapping("/languages")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MARKETING_MANAGER')")
    public ApiResponse<ContentLanguage> addLanguage(@Valid @RequestBody CreateLanguageRequest req) {
        ContentLanguage l = new ContentLanguage();
        l.setCode(req.code().trim().toLowerCase());
        l.setName(req.name().trim());
        l.setNativeName(req.nativeName());
        return ApiResponse.ok("Language added", languageRepository.save(l));
    }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<List<AuditLog>> auditLogs() {
        return ApiResponse.ok(auditLogRepository.findTop100ByOrderByCreatedAtDesc());
    }
}
