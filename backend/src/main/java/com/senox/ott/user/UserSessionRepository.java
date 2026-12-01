package com.senox.ott.user;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    List<UserSession> findByUserIdAndActiveTrueOrderByLastSeenAtDesc(Long userId);
    Optional<UserSession> findByIdAndUserId(Long id, Long userId);
    Optional<UserSession> findByRefreshTokenHashAndActiveTrue(String refreshTokenHash);
}
