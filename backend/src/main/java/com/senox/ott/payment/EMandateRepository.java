package com.senox.ott.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EMandateRepository extends JpaRepository<EMandate, Long> {
    List<EMandate> findByUserIdOrderByCreatedAtDesc(Long userId);
}
