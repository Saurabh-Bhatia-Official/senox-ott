package com.senox.ott.user;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DpdpRequestRepository extends JpaRepository<DpdpRequest, Long> {
    List<DpdpRequest> findByUserIdOrderByRequestedAtDesc(Long userId);
}
