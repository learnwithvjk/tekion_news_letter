package com.tekion.news.commons.repository;

import com.tekion.news.commons.model.UnifiedStoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UnifiedStoryRepository extends JpaRepository<UnifiedStoryEntity, String> {

    List<UnifiedStoryEntity> findAllByOrderByPublishedAtDesc();

    List<UnifiedStoryEntity> findByCategoryIgnoreCaseOrderByPublishedAtDesc(String category);

    @Query("""
            select distinct s from UnifiedStoryEntity s
            join s.attributions a
            where lower(a.sourceName) = lower(:sourceName)
            order by s.publishedAt desc
            """)
    List<UnifiedStoryEntity> findBySourceNameOrderByPublishedAtDesc(@Param("sourceName") String sourceName);

    @Query("""
            select distinct s from UnifiedStoryEntity s
            join s.attributions a
            where lower(a.sourceName) = lower(:sourceName)
              and lower(s.category) = lower(:category)
            order by s.publishedAt desc
            """)
    List<UnifiedStoryEntity> findBySourceNameAndCategoryOrderByPublishedAtDesc(
            @Param("sourceName") String sourceName,
            @Param("category") String category
    );

    @Query("""
            select s from UnifiedStoryEntity s
            join s.attributions a
            where lower(a.url) = lower(:url)
            """)
    List<UnifiedStoryEntity> findByAttributionUrl(@Param("url") String url);
}
