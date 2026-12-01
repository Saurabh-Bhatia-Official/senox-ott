package com.senox.ott.moderation;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CopyrightComplaintRepository extends JpaRepository<CopyrightComplaint, Long> {
    List<CopyrightComplaint> findAllByOrderByCreatedAtDesc();
    List<CopyrightComplaint> findByContentTitleIdOrderByCreatedAtDesc(Long contentTitleId);
}
