package com.senox.ott.media;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TranscodeJobRepository extends JpaRepository<TranscodeJob, Long> {
    List<TranscodeJob> findByContentTitleIdOrderByCreatedAtDesc(Long contentTitleId);
}
