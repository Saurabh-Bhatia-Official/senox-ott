package com.senox.ott.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    List<PaymentTransaction> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<PaymentTransaction> findAllByOrderByCreatedAtDesc();
    Optional<PaymentTransaction> findByGatewayOrderId(String gatewayOrderId);
}
