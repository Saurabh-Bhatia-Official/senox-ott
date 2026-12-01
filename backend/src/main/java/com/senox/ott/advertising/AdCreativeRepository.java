package com.senox.ott.advertising;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AdCreativeRepository extends JpaRepository<AdCreative, Long> {
    List<AdCreative> findByCampaignIdOrderByCreatedAtDesc(Long campaignId);
    List<AdCreative> findByPlacementAndActiveTrue(String placement);
}
