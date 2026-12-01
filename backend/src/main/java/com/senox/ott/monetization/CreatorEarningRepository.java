package com.senox.ott.monetization;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CreatorEarningRepository extends JpaRepository<CreatorEarning, Long> {
    List<CreatorEarning> findByCreatorIdOrderByCreatedAtDesc(Long creatorId);
    Optional<CreatorEarning> findByCreatorIdAndPeriodKey(Long creatorId, String periodKey);
}
