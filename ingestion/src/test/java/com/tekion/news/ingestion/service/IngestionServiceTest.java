package com.tekion.news.ingestion.service;

import com.tekion.news.commons.dto.IngestStatusResponse;
import com.tekion.news.commons.repository.UnifiedStoryRepository;
import com.tekion.news.ingestion.source.NewsSource;
import com.tekion.news.ingestion.source.SourceIngestionResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "news.ingestion.auto-ingest-on-startup=false")
@Import(IngestionServiceTest.FailingSourceConfig.class)
class IngestionServiceTest {

    @Autowired
    private IngestionService ingestionService;

    @Autowired
    private UnifiedStoryRepository storyRepository;

    @Test
    void refreshPersistsDeduplicatedStoriesAndSurvivesPartialFailure() {
        storyRepository.deleteAll();

        IngestStatusResponse response = ingestionService.refresh();

        assertThat(response.getSources()).hasSizeGreaterThanOrEqualTo(6);
        assertThat(response.getSources())
                .anyMatch(status -> "FailingSource".equals(status.getSourceName()) && !status.isSuccess());
        assertThat(response.getSources())
                .filteredOn(status -> !"FailingSource".equals(status.getSourceName()))
                .allMatch(status -> status.isSuccess());

        assertThat(response.getTotalStories()).isEqualTo(storyRepository.count());
        assertThat(storyRepository.findAll()).anySatisfy(story -> {
            assertThat(story.getTitle()).containsIgnoringCase("AI chip");
            assertThat(story.getAttributions().size()).isGreaterThanOrEqualTo(3);
        });
    }

    @Test
    void refreshIsIdempotentForSameSourceData() {
        storyRepository.deleteAll();
        IngestStatusResponse first = ingestionService.refresh();
        IngestStatusResponse second = ingestionService.refresh();

        assertThat(second.getTotalStories()).isEqualTo(first.getTotalStories());
        assertThat(storyRepository.count()).isEqualTo(first.getTotalStories());
    }

    @TestConfiguration
    static class FailingSourceConfig {
        @Bean
        NewsSource failingSource() {
            return new NewsSource() {
                @Override
                public String sourceName() {
                    return "FailingSource";
                }

                @Override
                public SourceIngestionResult ingest() {
                    throw new IllegalStateException("simulated source outage");
                }
            };
        }
    }
}
