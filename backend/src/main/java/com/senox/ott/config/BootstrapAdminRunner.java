package com.senox.ott.config;

import com.senox.ott.user.AdminSubRole;
import com.senox.ott.user.Role;
import com.senox.ott.user.User;
import com.senox.ott.user.UserRepository;
import com.senox.ott.user.ViewerProfile;
import com.senox.ott.user.ViewerProfileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class BootstrapAdminRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ViewerProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${SENOX_BOOTSTRAP_ADMIN_EMAIL:admin@senox.in}")
    private String adminEmail;

    @Value("${SENOX_BOOTSTRAP_ADMIN_PASSWORD:SenoxAdmin@2026!}")
    private String adminPassword;

    public BootstrapAdminRunner(UserRepository userRepository,
                                ViewerProfileRepository profileRepository,
                                PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.countByRole(Role.ADMIN) == 0) {
            User admin = new User();
            admin.setEmail(adminEmail);
            admin.setMobile("+919000000001");
            admin.setFullName("Senox Super Admin");
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            admin.setAdminSubRole(AdminSubRole.SUPER_ADMIN);
            admin.setEmailVerified(true);
            admin.setMobileVerified(true);
            admin.setMfaEnabled(true);
            admin.setMfaSecret("SENOX-MFA-DEFAULT");
            admin.setDpdpConsentedAt(Instant.now());
            userRepository.save(admin);

            ViewerProfile profile = new ViewerProfile();
            profile.setUserId(admin.getId());
            profile.setProfileName("Admin");
            profile.setDefaultProfile(true);
            profileRepository.save(profile);
        }
    }
}
