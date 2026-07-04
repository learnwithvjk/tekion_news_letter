package com.tekion.news.commons.repository;

import com.tekion.news.commons.model.SourceAttributionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SourceAttributionRepository extends JpaRepository<SourceAttributionEntity, Long> {

    Optional<SourceAttributionEntity> findBySourceNameAndSourceArticleId(String sourceName, String sourceArticleId);

    boolean existsBySourceNameAndSourceArticleId(String sourceName, String sourceArticleId);
}
