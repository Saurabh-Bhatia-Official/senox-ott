package com.senox.ott.creator;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CreatorProfileRepository extends JpaRepository<CreatorProfile, Long> {
    Optional<CreatorProfile> findByUserId(Long userId);
    List<CreatorProfile> findByKycStatusOrderByCreatedAtDesc(String kycStatus);
    long countByKycStatus(String kycStatus);
}
