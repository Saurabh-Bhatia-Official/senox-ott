package com.senox.ott.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubtitleTrackRepository extends JpaRepository<SubtitleTrack, Long> {
    List<SubtitleTrack> findByContentTitleId(Long contentTitleId);
}
