package com.senox.ott.creator;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CreatorFollowRepository extends JpaRepository<CreatorFollow, Long> {
    Optional<CreatorFollow> findByViewerUserIdAndCreatorId(Long viewerUserId, Long creatorId);
    boolean existsByViewerUserIdAndCreatorId(Long viewerUserId, Long creatorId);
}
