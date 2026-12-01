package com.senox.ott.advertising;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AdCampaignRepository extends JpaRepository<AdCampaign, Long> {
    List<AdCampaign> findByAdvertiserIdOrderByCreatedAtDesc(Long advertiserId);
    List<AdCampaign> findByStatusOrderByCreatedAtDesc(String status);
}
