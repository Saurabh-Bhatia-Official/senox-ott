package com.senox.ott.monetization;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PayoutRequestRepository extends JpaRepository<PayoutRequest, Long> {
    List<PayoutRequest> findByCreatorIdOrderByRequestedAtDesc(Long creatorId);
    List<PayoutRequest> findAllByOrderByRequestedAtDesc();
}
