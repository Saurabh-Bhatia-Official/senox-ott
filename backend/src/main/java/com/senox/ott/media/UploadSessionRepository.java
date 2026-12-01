package com.senox.ott.media;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UploadSessionRepository extends JpaRepository<UploadSession, Long> {
    List<UploadSession> findByCreatorIdOrderByCreatedAtDesc(Long creatorId);
}
