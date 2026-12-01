package com.senox.ott.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SeasonRepository extends JpaRepository<Season, Long> {
    List<Season> findByContentTitleIdOrderBySeasonNumberAsc(Long contentTitleId);
}
