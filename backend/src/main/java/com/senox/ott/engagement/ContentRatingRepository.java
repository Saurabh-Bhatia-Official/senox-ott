package com.senox.ott.engagement;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ContentRatingRepository extends JpaRepository<ContentRating, Long> {
    List<ContentRating> findByContentTitleIdOrderByUpdatedAtDesc(Long contentTitleId);
    Optional<ContentRating> findByUserIdAndContentTitleId(Long userId, Long contentTitleId);
}
