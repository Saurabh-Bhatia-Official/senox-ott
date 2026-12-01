package com.senox.ott.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.senox.ott.advertising.AdvertiserAccount;
import com.senox.ott.advertising.AdvertiserAccountRepository;
import com.senox.ott.common.ApiException;
import com.senox.ott.common.AuditLogService;
import com.senox.ott.config.AppProperties;
import com.senox.ott.config.JwtService;
import com.senox.ott.creator.CreatorProfile;
import com.senox.ott.creator.CreatorProfileRepository;
import com.senox.ott.notification.NotificationService;
import com.senox.ott.user.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final ViewerProfileRepository profileRepository;
    private final UserSessionRepository sessionRepository;
    private final OtpVerificationRepository otpRepository;
    private final CreatorProfileRepository creatorProfileRepository;
    private final AdvertiserAccountRepository advertiserRepository;
    private final DpdpRequestRepository dpdpRequestRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AppProperties properties;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;
    private final SecureRandom random = new SecureRandom();

    @Value("${senox.auth.expose-dev-otp:false}")
    private boolean exposeDevOtp;

    public AuthService(UserRepository userRepository,
                       ViewerProfileRepository profileRepository,
                       UserSessionRepository sessionRepository,
                       OtpVerificationRepository otpRepository,
                       CreatorProfileRepository creatorProfileRepository,
                       AdvertiserAccountRepository advertiserRepository,
                       DpdpRequestRepository dpdpRequestRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AppProperties properties,
                       NotificationService notificationService,
                       AuditLogService auditLogService,
                       ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.sessionRepository = sessionRepository;
        this.otpRepository = otpRepository;
        this.creatorProfileRepository = creatorProfileRepository;
        this.advertiserRepository = advertiserRepository;
        this.dpdpRequestRepository = dpdpRequestRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.properties = properties;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest req) {
        if (!req.dpdpConsentAccepted()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "DPDP Act 2023 consent is required to create an account");
        }
        if (userRepository.existsByEmailIgnoreCase(req.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }
        if (req.mobile() != null && !req.mobile().isBlank() && userRepository.existsByMobile(req.mobile())) {
            throw new ApiException(HttpStatus.CONFLICT, "Mobile number is already registered");
        }
        Role role = req.role() == null ? Role.VIEWER : req.role();
        if (role == Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Admin accounts cannot be self-registered");
        }

        User user = new User();
        user.setEmail(req.email().trim().toLowerCase());
        user.setMobile(req.mobile() == null || req.mobile().isBlank() ? null : req.mobile().trim());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setFullName(req.fullName().trim());
        user.setRole(role);
        user.setPreferredLanguage(req.preferredLanguage() == null ? "en" : req.preferredLanguage());
        user.setDpdpConsentVersion("v1.0");
        user.setDpdpConsentedAt(Instant.now());
        userRepository.save(user);

        ViewerProfile defaultProfile = new ViewerProfile();
        defaultProfile.setUserId(user.getId());
        defaultProfile.setProfileName(user.getFullName());
        defaultProfile.setAgeLimit(AgeRating.A);
        defaultProfile.setDefaultProfile(true);
        profileRepository.save(defaultProfile);

        if (role == Role.CREATOR) {
            CreatorProfile cp = new CreatorProfile();
            cp.setUserId(user.getId());
            cp.setChannelName(req.channelName() != null && !req.channelName().isBlank()
                    ? req.channelName().trim() : user.getFullName() + " Studio");
            cp.setPrimaryLanguage(user.getPreferredLanguage());
            creatorProfileRepository.save(cp);
        } else if (role == Role.ADVERTISER) {
            AdvertiserAccount adv = new AdvertiserAccount();
            adv.setUserId(user.getId());
            adv.setCompanyName(req.companyName() != null && !req.companyName().isBlank()
                    ? req.companyName().trim() : user.getFullName() + " Media");
            adv.setContactEmail(user.getEmail());
            advertiserRepository.save(adv);
        }

        notificationService.sendInApp(user.getId(), "Welcome to Senox OTT",
                "Your " + role.name().toLowerCase() + " account has been created.");
        auditLogService.logAsActor(user.getId(), role.name(), null, "USER_REGISTER", "USER", user.getId(),
                "Registered email " + user.getEmail());

        return issueTokens(user, UUID.randomUUID().toString(), "Primary Device", "WEB", null);
    }

    @Transactional
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest req, String ipAddress) {
        User user = findByIdentifier(req.identifier())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Account is " + user.getStatus());
        }
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        if (user.isMfaEnabled() || user.getRole() == Role.ADMIN) {
            if (req.mfaCode() == null || req.mfaCode().isBlank()) {
                sendOtpInternal(user.getEmail(), "EMAIL", "MFA", user);
                return new AuthDtos.AuthResponse(
                        null, null, user.getId(), user.getEmail(), user.getFullName(),
                        user.getRole(), user.getAdminSubRole(), user.getPreferredLanguage(),
                        user.isEmailVerified(), user.isMobileVerified(), true);
            }
            boolean secretMatch = user.getMfaSecret() != null && user.getMfaSecret().equals(req.mfaCode().trim());
            if (!secretMatch) {
                verifyOtp(new AuthDtos.OtpVerifyRequest(user.getEmail(), "MFA", req.mfaCode().trim()));
            }
        }

        user.setLastLoginAt(Instant.now());
        userRepository.save(user);
        auditLogService.logAsActor(user.getId(), user.getRole().name(),
                user.getAdminSubRole() == null ? null : user.getAdminSubRole().name(),
                "USER_LOGIN", "USER", user.getId(), "Logged in from " + (req.platform() == null ? "WEB" : req.platform()));

        return issueTokens(user,
                req.deviceId() == null ? UUID.randomUUID().toString() : req.deviceId(),
                req.deviceName() == null ? "Web Client" : req.deviceName(),
                req.platform() == null ? "WEB" : req.platform(),
                ipAddress);
    }

    @Transactional
    public Map<String, Object> sendOtp(AuthDtos.OtpSendRequest req) {
        User user = findByIdentifier(req.identifier()).orElse(null);
        String code = sendOtpInternal(req.identifier().trim(), req.channel().toUpperCase(), req.purpose().toUpperCase(), user);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("identifier", req.identifier());
        out.put("channel", req.channel().toUpperCase());
        out.put("purpose", req.purpose().toUpperCase());
        out.put("expiresInSeconds", 600);
        if (exposeDevOtp) {
            out.put("devOtpCode", code);
        }
        return out;
    }

    private String sendOtpInternal(String identifier, String channel, String purpose, User user) {
        String code = String.format("%06d", random.nextInt(1_000_000));
        OtpVerification otp = new OtpVerification();
        otp.setIdentifier(identifier);
        otp.setChannel(channel);
        otp.setPurpose(purpose);
        otp.setCode(code);
        otp.setDltTemplateId("SMS".equals(channel) ? "DLT_SENOX_OTP_01" : null);
        otp.setExpiresAt(Instant.now().plusSeconds(600));
        otpRepository.save(otp);

        if (user != null) {
            if ("SMS".equals(channel)) {
                notificationService.sendDltSms(user.getId(), identifier, "DLT_SENOX_OTP_01",
                        "Your Senox OTT verification OTP is " + code + ". Valid for 10 minutes.");
            } else {
                notificationService.sendEmail(user.getId(), identifier,
                        "Senox OTT Verification Code",
                        "Your verification OTP is: " + code + " (valid for 10 minutes).");
            }
        }
        return code;
    }

    @Transactional
    public void verifyOtp(AuthDtos.OtpVerifyRequest req) {
        OtpVerification otp = otpRepository
                .findTopByIdentifierIgnoreCaseAndPurposeAndVerifiedFalseOrderByCreatedAtDesc(
                        req.identifier().trim(), req.purpose().toUpperCase())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "No active OTP found"));
        if (otp.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "OTP has expired");
        }
        if (!otp.getCode().equals(req.code().trim())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid OTP code");
        }
        otp.setVerified(true);
        otpRepository.save(otp);

        findByIdentifier(req.identifier()).ifPresent(user -> {
            if ("EMAIL".equalsIgnoreCase(otp.getChannel())) {
                user.setEmailVerified(true);
            } else if ("SMS".equalsIgnoreCase(otp.getChannel())) {
                user.setMobileVerified(true);
            }
            userRepository.save(user);
        });
    }

    @Transactional
    public void resetPassword(AuthDtos.PasswordResetRequest req) {
        verifyOtp(new AuthDtos.OtpVerifyRequest(req.identifier(), "PASSWORD_RESET", req.otpCode()));
        User user = findByIdentifier(req.identifier())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found"));
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);
        auditLogService.logAsActor(user.getId(), user.getRole().name(), null,
                "PASSWORD_RESET", "USER", user.getId(), "Password updated via OTP");
    }

    @Transactional
    public AuthDtos.AuthResponse refresh(AuthDtos.RefreshTokenRequest req) {
        String hash = sha256(req.refreshToken());
        UserSession session = sessionRepository.findByRefreshTokenHashAndActiveTrue(hash)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        if (session.getExpiresAt().isBefore(Instant.now())) {
            session.setActive(false);
            sessionRepository.save(session);
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Session expired");
        }
        User user = userRepository.findById(session.getUserId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));
        String newRefresh = UUID.randomUUID() + "-" + UUID.randomUUID();
        session.setRefreshTokenHash(sha256(newRefresh));
        session.setLastSeenAt(Instant.now());
        sessionRepository.save(session);

        String access = jwtService.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole().name(),
                user.getAdminSubRole() == null ? null : user.getAdminSubRole().name());
        return new AuthDtos.AuthResponse(
                access, newRefresh, user.getId(), user.getEmail(), user.getFullName(),
                user.getRole(), user.getAdminSubRole(), user.getPreferredLanguage(),
                user.isEmailVerified(), user.isMobileVerified(), false);
    }

    @Transactional
    public String exportUserData(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("user", toDto(user));
        payload.put("profiles", profileRepository.findByUserIdOrderByIdAsc(userId));
        payload.put("sessions", sessionRepository.findByUserIdAndActiveTrueOrderByLastSeenAtDesc(userId));
        payload.put("exportedAt", Instant.now().toString());
        try {
            String json = objectMapper.writeValueAsString(payload);
            DpdpRequest req = new DpdpRequest();
            req.setUserId(userId);
            req.setRequestType("EXPORT");
            req.setStatus("COMPLETED");
            req.setExportPayloadJson(json);
            req.setCompletedAt(Instant.now());
            dpdpRequestRepository.save(req);
            auditLogService.log("DPDP_DATA_EXPORT", "USER", userId, "User data exported");
            return json;
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to serialize export payload");
        }
    }

    @Transactional
    public void requestAccountDeletion(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        user.setStatus("DELETED");
        user.setEmail("deleted-" + userId + "@redacted.senox.in");
        user.setMobile(null);
        user.setFullName("Deleted User");
        userRepository.save(user);

        sessionRepository.findByUserIdAndActiveTrueOrderByLastSeenAtDesc(userId).forEach(s -> {
            s.setActive(false);
            sessionRepository.save(s);
        });

        DpdpRequest req = new DpdpRequest();
        req.setUserId(userId);
        req.setRequestType("DELETE");
        req.setStatus("COMPLETED");
        req.setCompletedAt(Instant.now());
        dpdpRequestRepository.save(req);
        auditLogService.log("DPDP_ACCOUNT_DELETE", "USER", userId, "Account anonymized per DPDP Act 2023");
    }

    public AuthDtos.UserProfileDto toDto(User u) {
        return new AuthDtos.UserProfileDto(
                u.getId(), u.getEmail(), u.getMobile(), u.getFullName(),
                u.getRole(), u.getAdminSubRole(), u.getStatus(),
                u.isEmailVerified(), u.isMobileVerified(), u.isMfaEnabled(),
                u.getPreferredLanguage(), u.getDpdpConsentVersion(), u.getDpdpConsentedAt());
    }

    private Optional<User> findByIdentifier(String identifier) {
        String clean = identifier.trim();
        Optional<User> byEmail = userRepository.findByEmailIgnoreCase(clean);
        return byEmail.isPresent() ? byEmail : userRepository.findByMobile(clean);
    }

    private AuthDtos.AuthResponse issueTokens(User user, String deviceId, String deviceName, String platform, String ipAddress) {
        String refreshToken = UUID.randomUUID() + "-" + UUID.randomUUID();
        UserSession session = new UserSession();
        session.setUserId(user.getId());
        session.setDeviceId(deviceId);
        session.setDeviceName(deviceName);
        session.setPlatform(platform);
        session.setIpAddress(ipAddress);
        session.setRefreshTokenHash(sha256(refreshToken));
        session.setExpiresAt(Instant.now().plusMillis(properties.getJwt().getRefreshExpirationMs()));
        sessionRepository.save(session);

        String accessToken = jwtService.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole().name(),
                user.getAdminSubRole() == null ? null : user.getAdminSubRole().name());

        return new AuthDtos.AuthResponse(
                accessToken, refreshToken, user.getId(), user.getEmail(), user.getFullName(),
                user.getRole(), user.getAdminSubRole(), user.getPreferredLanguage(),
                user.isEmailVerified(), user.isMobileVerified(), false);
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}
