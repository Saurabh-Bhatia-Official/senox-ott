package com.senox.ott.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AudioTrackRepository extends JpaRepository<AudioTrack, Long> {
    List<AudioTrack> findByContentTitleId(Long contentTitleId);
}
