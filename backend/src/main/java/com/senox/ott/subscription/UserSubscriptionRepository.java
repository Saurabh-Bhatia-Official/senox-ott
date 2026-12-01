package com.senox.ott.subscription;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserSubscriptionRepository extends JpaRepository<UserSubscription, Long> {
    List<UserSubscription> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<UserSubscription> findFirstByUserIdAndStatusOrderByCurrentPeriodEndDesc(Long userId, String status);
    long countByStatus(String status);
}
