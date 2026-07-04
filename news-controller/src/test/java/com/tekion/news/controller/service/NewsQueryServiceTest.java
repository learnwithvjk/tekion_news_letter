package com.tekion.news.controller.service;

import com.tekion.news.commons.dto.StoryResponse;
import com.tekion.news.commons.model.SourceAttributionEntity;
import com.tekion.news.commons.model.UnifiedStoryEntity;
import com.tekion.news.commons.repository.UnifiedStoryRepository;
import com.tekion.news.controller.web.StoryNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class NewsQueryServiceTest {

    @Autowired
    private NewsQueryService newsQueryService;

    @Autowired
    private UnifiedStoryRepository storyRepository;

    @BeforeEach
    void setUp() {
        storyRepository.deleteAll();

        UnifiedStoryEntity newer = story("s-new", "Newer story", "tech", Instant.parse("2026-07-02T10:00:00Z"));
        newer.addAttribution(attribution("TechCrunch", "tc-1", "https://tc.example/new", "Newer story"));

        UnifiedStoryEntity older = story("s-old", "Older story", "business", Instant.parse("2026-07-01T10:00:00Z"));
        older.addAttribution(attribution("AP News", "ap-1", "https://ap.example/old", "Older story"));

        UnifiedStoryEntity shared = story("s-shared", "Shared story", "tech", Instant.parse("2026-07-01T12:00:00Z"));
        shared.addAttribution(attribution("TechCrunch", "tc-2", "https://tc.example/shared", "Shared story"));
        shared.addAttribution(attribution("Bloomberg", "bb-2", "https://bb.example/shared", "Shared story"));

        storyRepository.saveAll(List.of(newer, older, shared));
    }

    @Test
    void listsByRecencyDescending() {
        List<StoryResponse> stories = newsQueryService.listStories(null, null);

        assertThat(stories).extracting(StoryResponse::getStoryId)
                .containsExactly("s-new", "s-shared", "s-old");
    }

    @Test
    void filtersBySource() {
        List<StoryResponse> stories = newsQueryService.listStories("TechCrunch", null);

        assertThat(stories).extracting(StoryResponse::getStoryId)
                .containsExactly("s-new", "s-shared");
    }

    @Test
    void filtersByCategory() {
        List<StoryResponse> stories = newsQueryService.listStories(null, "business");

        assertThat(stories).extracting(StoryResponse::getStoryId).containsExactly("s-old");
    }

    @Test
    void filtersBySourceAndCategory() {
        List<StoryResponse> stories = newsQueryService.listStories("TechCrunch", "tech");

        assertThat(stories).extracting(StoryResponse::getStoryId)
                .containsExactly("s-new", "s-shared");
    }

    @Test
    void returnsStoryWithAttributions() {
        StoryResponse story = newsQueryService.getStory("s-shared");

        assertThat(story.getTitle()).isEqualTo("Shared story");
        assertThat(story.getAttributions()).hasSize(2);
    }

    @Test
    void throwsWhenStoryMissing() {
        assertThatThrownBy(() -> newsQueryService.getStory("missing"))
                .isInstanceOf(StoryNotFoundException.class);
    }

    private static UnifiedStoryEntity story(String id, String title, String category, Instant publishedAt) {
        UnifiedStoryEntity entity = new UnifiedStoryEntity();
        entity.setStoryId(id);
        entity.setTitle(title);
        entity.setSummary(title + " summary");
        entity.setCategory(category);
        entity.setPublishedAt(publishedAt);
        entity.setUpdatedAt(publishedAt);
        return entity;
    }

    private static SourceAttributionEntity attribution(
            String sourceName,
            String sourceArticleId,
            String url,
            String originalTitle
    ) {
        SourceAttributionEntity attribution = new SourceAttributionEntity();
        attribution.setSourceName(sourceName);
        attribution.setSourceArticleId(sourceArticleId);
        attribution.setUrl(url);
        attribution.setOriginalTitle(originalTitle);
        return attribution;
    }
}
