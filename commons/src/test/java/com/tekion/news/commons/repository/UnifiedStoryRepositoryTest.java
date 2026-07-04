package com.tekion.news.commons.repository;

import com.tekion.news.commons.model.SourceAttributionEntity;
import com.tekion.news.commons.model.UnifiedStoryEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UnifiedStoryRepositoryTest {

    @Autowired
    private UnifiedStoryRepository storyRepository;

    @Autowired
    private SourceAttributionRepository attributionRepository;

    @BeforeEach
    void setUp() {
        storyRepository.deleteAll();
    }

    @Test
    void saveAndLoadStoryWithAttributions() {
        UnifiedStoryEntity story = story("story-1", "AI chip breakthrough", "tech", Instant.parse("2026-07-01T10:00:00Z"));
        story.addAttribution(attribution("TechCrunch", "tc-1", "https://tc.example/ai", "AI chip breakthrough"));
        story.addAttribution(attribution("AP News", "ap-1", "https://ap.example/ai", "AI chip breakthrough announced"));

        storyRepository.saveAndFlush(story);

        Optional<UnifiedStoryEntity> loaded = storyRepository.findById("story-1");
        assertThat(loaded).isPresent();
        assertThat(loaded.get().getTitle()).isEqualTo("AI chip breakthrough");
        assertThat(loaded.get().getAttributions()).hasSize(2);
        assertThat(loaded.get().getAttributions())
                .extracting(SourceAttributionEntity::getSourceName)
                .containsExactlyInAnyOrder("TechCrunch", "AP News");
    }

    @Test
    void findAllOrderedByRecencyDescending() {
        storyRepository.save(story("older", "Older story", "tech", Instant.parse("2026-06-01T10:00:00Z")));
        storyRepository.save(story("newer", "Newer story", "tech", Instant.parse("2026-07-01T10:00:00Z")));

        List<UnifiedStoryEntity> stories = storyRepository.findAllByOrderByPublishedAtDesc();

        assertThat(stories).extracting(UnifiedStoryEntity::getStoryId).containsExactly("newer", "older");
    }

    @Test
    void filterByCategory() {
        storyRepository.save(story("tech-1", "Chip news", "tech", Instant.parse("2026-07-01T10:00:00Z")));
        storyRepository.save(story("biz-1", "Market news", "business", Instant.parse("2026-07-02T10:00:00Z")));

        List<UnifiedStoryEntity> techStories = storyRepository.findByCategoryIgnoreCaseOrderByPublishedAtDesc("TECH");

        assertThat(techStories).hasSize(1);
        assertThat(techStories.get(0).getStoryId()).isEqualTo("tech-1");
    }

    @Test
    void filterBySourceName() {
        UnifiedStoryEntity shared = story("shared", "Shared story", "tech", Instant.parse("2026-07-01T10:00:00Z"));
        shared.addAttribution(attribution("TechCrunch", "tc-9", "https://tc.example/shared", "Shared story"));
        shared.addAttribution(attribution("Bloomberg", "bb-9", "https://bb.example/shared", "Shared story"));

        UnifiedStoryEntity onlyAp = story("ap-only", "AP only", "world", Instant.parse("2026-07-02T10:00:00Z"));
        onlyAp.addAttribution(attribution("AP News", "ap-9", "https://ap.example/only", "AP only"));

        storyRepository.save(shared);
        storyRepository.save(onlyAp);

        List<UnifiedStoryEntity> techCrunchStories =
                storyRepository.findBySourceNameOrderByPublishedAtDesc("techcrunch");

        assertThat(techCrunchStories).hasSize(1);
        assertThat(techCrunchStories.get(0).getStoryId()).isEqualTo("shared");
    }

    @Test
    void filterBySourceAndCategory() {
        UnifiedStoryEntity match = story("match", "Match", "tech", Instant.parse("2026-07-01T10:00:00Z"));
        match.addAttribution(attribution("TechCrunch", "tc-m", "https://tc.example/m", "Match"));

        UnifiedStoryEntity wrongCategory = story("wrong-cat", "Wrong cat", "business", Instant.parse("2026-07-02T10:00:00Z"));
        wrongCategory.addAttribution(attribution("TechCrunch", "tc-w", "https://tc.example/w", "Wrong cat"));

        storyRepository.save(match);
        storyRepository.save(wrongCategory);

        List<UnifiedStoryEntity> results =
                storyRepository.findBySourceNameAndCategoryOrderByPublishedAtDesc("TechCrunch", "tech");

        assertThat(results).extracting(UnifiedStoryEntity::getStoryId).containsExactly("match");
    }

    @Test
    void findAttributionBySourceAndArticleId() {
        UnifiedStoryEntity story = story("story-attr", "Attr story", "tech", Instant.parse("2026-07-01T10:00:00Z"));
        story.addAttribution(attribution("Reuters", "reu-1", "https://reu.example/1", "Attr story"));
        storyRepository.save(story);

        assertThat(attributionRepository.findBySourceNameAndSourceArticleId("Reuters", "reu-1")).isPresent();
        assertThat(attributionRepository.existsBySourceNameAndSourceArticleId("Reuters", "missing")).isFalse();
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
