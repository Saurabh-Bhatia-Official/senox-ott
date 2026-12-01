package com.senox.ott.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContentLanguageRepository extends JpaRepository<ContentLanguage, Long> {
    List<ContentLanguage> findByActiveTrueOrderByNameAsc();
}
