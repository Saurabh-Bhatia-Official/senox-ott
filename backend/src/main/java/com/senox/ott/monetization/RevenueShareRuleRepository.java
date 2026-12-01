package com.senox.ott.monetization;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RevenueShareRuleRepository extends JpaRepository<RevenueShareRule, Long> {
    Optional<RevenueShareRule> findFirstByActiveTrueOrderByVersionNumberDesc();
    Optional<RevenueShareRule> findTopByOrderByVersionNumberDesc();
}
