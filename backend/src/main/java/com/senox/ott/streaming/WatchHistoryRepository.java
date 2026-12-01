package com.senox.ott.streaming;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WatchHistoryRepository extends JpaRepository<WatchHistory, Long> {
    List<WatchHistory> findByUserIdOrderByLastWatchedAtDesc(Long userId);
    Optional<WatchHistory> findByUserIdAndContentTitleIdAndEpisodeId(Long userId, Long contentTitleId, Long episodeId);
}
