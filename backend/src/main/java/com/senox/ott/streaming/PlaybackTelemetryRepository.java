package com.senox.ott.streaming;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaybackTelemetryRepository extends JpaRepository<PlaybackTelemetry, Long> {
    long countByErrorCodeIsNotNull();
}
