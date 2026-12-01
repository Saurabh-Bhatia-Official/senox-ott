package com.senox.ott.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EpisodeRepository extends JpaRepository<Episode, Long> {
    List<Episode> findBySeasonIdOrderByEpisodeNumberAsc(Long seasonId);
    List<Episode> findByContentTitleIdOrderByEpisodeNumberAsc(Long contentTitleId);
}
