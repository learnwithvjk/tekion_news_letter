package com.tekion.news.ingestion.service;

import com.tekion.news.commons.model.UnifiedStoryEntity;
import com.tekion.news.ingestion.model.NormalizedArticle;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DeduplicationServiceTest {

    private final DeduplicationService service = new DeduplicationService();

    @Test
    void mergesByNormalizedUrl() {
        NormalizedArticle first = article("TechCrunch", "tc-1", "AI chip breakthrough",
                "https://example.com/story?utm_source=x", Instant.parse("2026-07-01T09:00:00Z"));
        NormalizedArticle second = article("AP News", "ap-1", "Different title wording",
                "https://example.com/story/", Instant.parse("2026-07-01T10:00:00Z"));

        List<UnifiedStoryEntity> stories = service.merge(List.of(), List.of(first, second));

        assertThat(stories).hasSize(1);
        assertThat(stories.get(0).getAttributions()).hasSize(2);
        assertThat(stories.get(0).getPublishedAt()).isEqualTo(Instant.parse("2026-07-01T10:00:00Z"));
    }

    @Test
    void mergesNearDuplicateTitles() {
        NormalizedArticle first = article("TechCrunch", "tc-1", "AI chip breakthrough accelerates training",
                "https://tc.example/1", Instant.parse("2026-07-01T09:00:00Z"));
        NormalizedArticle second = article("Reuters", "reu-1", "AI chip breakthrough accelerates training",
                "https://reu.example/1", Instant.parse("2026-07-01T09:15:00Z"));

        List<UnifiedStoryEntity> stories = service.merge(List.of(), List.of(first, second));

        assertThat(stories).hasSize(1);
        assertThat(stories.get(0).getAttributions())
                .extracting(attr -> attr.getSourceName())
                .containsExactlyInAnyOrder("TechCrunch", "Reuters");
    }

    @Test
    void keepsDistinctStoriesSeparate() {
        NormalizedArticle first = article("TechCrunch", "tc-1", "AI chip breakthrough accelerates training",
                "https://tc.example/1", Instant.parse("2026-07-01T09:00:00Z"));
        NormalizedArticle second = article("AP News", "ap-2", "Central bank holds interest rates steady",
                "https://ap.example/2", Instant.parse("2026-07-01T11:00:00Z"));

        List<UnifiedStoryEntity> stories = service.merge(List.of(), List.of(first, second));

        assertThat(stories).hasSize(2);
    }

    @Test
    void fingerprintRemovesStopwordsAndPunctuation() {
        assertThat(DeduplicationService.fingerprint("The AI chip, breakthrough!"))
                .isEqualTo("ai chip breakthrough");
    }

    private static NormalizedArticle article(
            String source,
            String id,
            String title,
            String url,
            Instant publishedAt
    ) {
        return new NormalizedArticle(id, title, title + " summary", source, publishedAt, url, "tech");
    }
}
