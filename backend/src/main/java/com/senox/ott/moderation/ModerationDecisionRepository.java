package com.senox.ott.moderation;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ModerationDecisionRepository extends JpaRepository<ModerationDecision, Long> {
    List<ModerationDecision> findByContentTitleIdOrderByCreatedAtDesc(Long contentTitleId);
}
