package com.senox.ott.auth;

import com.senox.ott.common.ApiException;
import com.senox.ott.common.ApiResponse;
import com.senox.ott.config.SecurityUser;
import com.senox.ott.notification.Notification;
import com.senox.ott.notification.NotificationRepository;
import com.senox.ott.user.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/account")
public class AccountController {

    private final UserRepository userRepository;
    private final ViewerProfileRepository profileRepository;
    private final UserSessionRepository sessionRepository;
    private final NotificationRepository notificationRepository;
    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;

    public AccountController(UserRepository userRepository,
                             ViewerProfileRepository profileRepository,
                             UserSessionRepository sessionRepository,
                             NotificationRepository notificationRepository,
                             AuthService authService,
                             PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.sessionRepository = sessionRepository;
        this.notificationRepository = notificationRepository;
        this.authService = authService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/me")
    public ApiResponse<AuthDtos.UserProfileDto> me(@AuthenticationPrincipal SecurityUser principal) {
        User user = userRepository.findById(principal.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        return ApiResponse.ok(authService.toDto(user));
    }

    @PutMapping("/me")
    public ApiResponse<AuthDtos.UserProfileDto> updateMe(@AuthenticationPrincipal SecurityUser principal,
                                                         @RequestBody AuthDtos.UpdateAccountRequest req) {
        User user = userRepository.findById(principal.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        if (req.fullName() != null && !req.fullName().isBlank()) user.setFullName(req.fullName().trim());
        if (req.mobile() != null && !req.mobile().isBlank()) user.setMobile(req.mobile().trim());
        if (req.preferredLanguage() != null && !req.preferredLanguage().isBlank()) {
            user.setPreferredLanguage(req.preferredLanguage().trim());
        }
        return ApiResponse.ok("Account updated", authService.toDto(userRepository.save(user)));
    }

    @GetMapping("/profiles")
    public ApiResponse<List<ViewerProfile>> listProfiles(@AuthenticationPrincipal SecurityUser principal) {
        return ApiResponse.ok(profileRepository.findByUserIdOrderByIdAsc(principal.userId()));
    }

    @PostMapping("/profiles")
    public ApiResponse<ViewerProfile> createProfile(@AuthenticationPrincipal SecurityUser principal,
                                                    @Valid @RequestBody AuthDtos.CreateViewerProfileRequest req) {
        ViewerProfile profile = new ViewerProfile();
        profile.setUserId(principal.userId());
        profile.setProfileName(req.profileName().trim());
        profile.setAvatarUrl(req.avatarUrl());
        profile.setKidsProfile(req.kidsProfile());
        profile.setAgeLimit(req.kidsProfile() ? AgeRating.U7 : (req.ageLimit() == null ? AgeRating.A : req.ageLimit()));
        if (req.parentalPin() != null && !req.parentalPin().isBlank()) {
            profile.setParentalPinHash(passwordEncoder.encode(req.parentalPin().trim()));
        }
        return ApiResponse.ok("Profile created", profileRepository.save(profile));
    }

    @PostMapping("/profiles/{profileId}/verify-pin")
    public ApiResponse<Boolean> verifyParentalPin(@AuthenticationPrincipal SecurityUser principal,
                                                  @PathVariable Long profileId,
                                                  @Valid @RequestBody AuthDtos.VerifyPinRequest req) {
        ViewerProfile profile = profileRepository.findByIdAndUserId(profileId, principal.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Profile not found"));
        boolean valid = profile.getParentalPinHash() == null
                || passwordEncoder.matches(req.pin().trim(), profile.getParentalPinHash());
        if (!valid) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Invalid parental control PIN");
        }
        return ApiResponse.ok(true);
    }

    @GetMapping("/devices")
    public ApiResponse<List<UserSession>> listDevices(@AuthenticationPrincipal SecurityUser principal) {
        return ApiResponse.ok(sessionRepository.findByUserIdAndActiveTrueOrderByLastSeenAtDesc(principal.userId()));
    }

    @DeleteMapping("/devices/{sessionId}")
    public ApiResponse<Void> revokeDevice(@AuthenticationPrincipal SecurityUser principal,
                                          @PathVariable Long sessionId) {
        UserSession session = sessionRepository.findByIdAndUserId(sessionId, principal.userId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Device session not found"));
        session.setActive(false);
        sessionRepository.save(session);
        return ApiResponse.ok("Device removed", null);
    }

    @GetMapping("/notifications")
    public ApiResponse<List<Notification>> listNotifications(@AuthenticationPrincipal SecurityUser principal) {
        return ApiResponse.ok(notificationRepository.findByUserIdOrderByCreatedAtDesc(principal.userId()));
    }

    @PostMapping("/notifications/{id}/read")
    public ApiResponse<Void> markNotificationRead(@AuthenticationPrincipal SecurityUser principal,
                                                  @PathVariable Long id) {
        notificationRepository.findById(id).ifPresent(n -> {
            if (n.getUserId().equals(principal.userId())) {
                n.setReadFlag(true);
                notificationRepository.save(n);
            }
        });
        return ApiResponse.ok("Marked read", null);
    }

    @PostMapping("/dpdp/export")
    public ApiResponse<String> exportDpdpData(@AuthenticationPrincipal SecurityUser principal) {
        return ApiResponse.ok("DPDP data export ready", authService.exportUserData(principal.userId()));
    }

    @DeleteMapping("/dpdp/delete")
    public ApiResponse<Void> deleteAccount(@AuthenticationPrincipal SecurityUser principal) {
        authService.requestAccountDeletion(principal.userId());
        return ApiResponse.ok("Account deleted per DPDP Act 2023", null);
    }
}
