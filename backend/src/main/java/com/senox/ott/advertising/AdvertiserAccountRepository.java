package com.senox.ott.advertising;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AdvertiserAccountRepository extends JpaRepository<AdvertiserAccount, Long> {
    Optional<AdvertiserAccount> findByUserId(Long userId);
}
