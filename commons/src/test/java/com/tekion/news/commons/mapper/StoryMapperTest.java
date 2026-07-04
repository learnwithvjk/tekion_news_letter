package com.tekion.news.commons.mapper;

import com.tekion.news.commons.dto.StoryResponse;
import com.tekion.news.commons.model.SourceAttributionEntity;
import com.tekion.news.commons.model.UnifiedStoryEntity;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class StoryMapperTest {

    @Test
    void mapsEntityToResponseIncludingAttributions() {
        UnifiedStoryEntity story = new UnifiedStoryEntity();
        story.setStoryId("s1");
        story.setTitle("Title");
        story.setSummary("Summary");
        story.setCategory("tech");
        story.setPublishedAt(Instant.parse("2026-07-01T12:00:00Z"));
        story.setUpdatedAt(Instant.parse("2026-07-01T12:00:00Z"));

        SourceAttributionEntity attribution = new SourceAttributionEntity();
        attribution.setSourceName("TechCrunch");
        attribution.setSourceArticleId("tc-1");
        attribution.setUrl("https://tc.example/1");
        attribution.setOriginalTitle("Title");
        story.addAttribution(attribution);

        StoryResponse response = StoryMapper.toResponse(story);

        assertThat(response.getStoryId()).isEqualTo("s1");
        assertThat(response.getTitle()).isEqualTo("Title");
        assertThat(response.getAttributions()).hasSize(1);
        assertThat(response.getAttributions().get(0).getSourceName()).isEqualTo("TechCrunch");
    }
}
