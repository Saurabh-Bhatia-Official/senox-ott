package com.senox.ott.streaming;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ActiveStreamRepository extends JpaRepository<ActiveStream, Long> {
    List<ActiveStream> findByUserIdAndActiveTrueAndExpiresAtAfter(Long userId, Instant now);
    Optional<ActiveStream> findByStreamTokenIdAndActiveTrue(String streamTokenId);
    Optional<ActiveStream> findByUserIdAndDeviceIdAndActiveTrue(Long userId, String deviceId);
}
