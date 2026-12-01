package com.senox.ott.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface ContentTitleRepository extends JpaRepository<ContentTitle, Long> {
    List<ContentTitle> findByCreatorIdOrderByCreatedAtDesc(Long creatorId);
    List<ContentTitle> findByStatusOrderByCreatedAtDesc(String status);
    List<ContentTitle> findByStatusInOrderByCreatedAtDesc(List<String> statuses);
    List<ContentTitle> findByStatusAndFeaturedTrueOrderByPublishedAtDesc(String status);
    List<ContentTitle> findByStatusOrderByTotalViewsDesc(String status);
    List<ContentTitle> findByStatusOrderByPublishedAtDesc(String status);
    List<ContentTitle> findByStatusAndScheduledPublishAtLessThanEqual(String status, Instant now);
    long countByStatus(String status);
}
