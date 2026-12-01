package com.senox.ott.auth;

import com.senox.ott.user.AdminSubRole;
import com.senox.ott.user.AgeRating;
import com.senox.ott.user.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public class AuthDtos {

    public record RegisterRequest(
            @NotBlank @Email String email,
            String mobile,
            @NotBlank @Size(min = 8) String password,
            @NotBlank String fullName,
            Role role,
            String channelName,
            String companyName,
            String preferredLanguage,
            boolean dpdpConsentAccepted
    ) {}

    public record LoginRequest(
            @NotBlank String identifier,
            @NotBlank String password,
            String mfaCode,
            String deviceId,
            String deviceName,
            String platform
    ) {}

    public record OtpSendRequest(
            @NotBlank String identifier,
            @NotBlank String channel,
            @NotBlank String purpose
    ) {}

    public record OtpVerifyRequest(
            @NotBlank String identifier,
            @NotBlank String purpose,
            @NotBlank String code
    ) {}

    public record PasswordResetRequest(
            @NotBlank String identifier,
            @NotBlank String otpCode,
            @NotBlank @Size(min = 8) String newPassword
    ) {}

    public record RefreshTokenRequest(@NotBlank String refreshToken) {}

    public record AuthResponse(
            String accessToken,
            String refreshToken,
            Long userId,
            String email,
            String fullName,
            Role role,
            AdminSubRole adminSubRole,
            String preferredLanguage,
            boolean emailVerified,
            boolean mobileVerified,
            boolean mfaRequired
    ) {}

    public record UserProfileDto(
            Long id,
            String email,
            String mobile,
            String fullName,
            Role role,
            AdminSubRole adminSubRole,
            String status,
            boolean emailVerified,
            boolean mobileVerified,
            boolean mfaEnabled,
            String preferredLanguage,
            String dpdpConsentVersion,
            Instant dpdpConsentedAt
    ) {}

    public record UpdateAccountRequest(
            String fullName,
            String mobile,
            String preferredLanguage
    ) {}

    public record CreateViewerProfileRequest(
            @NotBlank String profileName,
            String avatarUrl,
            boolean kidsProfile,
            AgeRating ageLimit,
            String parentalPin
    ) {}

    public record VerifyPinRequest(@NotBlank String pin) {}
}
