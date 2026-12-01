package com.senox.ott.advertising;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;

public interface AdImpressionRepository extends JpaRepository<AdImpression, Long> {
    long countByCampaignIdAndViewerUserIdAndEventTypeAndCreatedAtAfter(
            Long campaignId, Long viewerUserId, String eventType, Instant after);
    long countByCampaignIdAndEventType(Long campaignId, String eventType);
}
