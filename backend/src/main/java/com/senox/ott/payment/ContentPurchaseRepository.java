package com.senox.ott.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContentPurchaseRepository extends JpaRepository<ContentPurchase, Long> {
    List<ContentPurchase> findByUserIdAndContentTitleId(Long userId, Long contentTitleId);
    List<ContentPurchase> findByUserIdOrderByCreatedAtDesc(Long userId);
}
