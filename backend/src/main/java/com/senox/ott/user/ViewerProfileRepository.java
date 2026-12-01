package com.senox.ott.user;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ViewerProfileRepository extends JpaRepository<ViewerProfile, Long> {
    List<ViewerProfile> findByUserIdOrderByIdAsc(Long userId);
    Optional<ViewerProfile> findByIdAndUserId(Long id, Long userId);
    Optional<ViewerProfile> findFirstByUserIdAndDefaultProfileTrue(Long userId);
}
