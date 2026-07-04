package com.tekion.news.ingestion.service;

import com.tekion.news.commons.dto.IngestStatusResponse;
import com.tekion.news.commons.dto.SourceIngestStatus;
import com.tekion.news.commons.model.UnifiedStoryEntity;
import com.tekion.news.commons.repository.UnifiedStoryRepository;
import com.tekion.news.ingestion.model.NormalizedArticle;
import com.tekion.news.ingestion.source.NewsSource;
import com.tekion.news.ingestion.source.SourceIngestionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class IngestionService {

    private static final Logger log = LoggerFactory.getLogger(IngestionService.class);

    private final List<NewsSource> newsSources;
    private final DeduplicationService deduplicationService;
    private final UnifiedStoryRepository storyRepository;

    public IngestionService(
            List<NewsSource> newsSources,
            DeduplicationService deduplicationService,
            UnifiedStoryRepository storyRepository
    ) {
        this.newsSources = newsSources;
        this.deduplicationService = deduplicationService;
        this.storyRepository = storyRepository;
    }

    @Transactional
    public IngestStatusResponse refresh() {
        List<SourceIngestStatus> statuses = new ArrayList<>();
        List<NormalizedArticle> allArticles = new ArrayList<>();

        for (NewsSource source : newsSources) {
            SourceIngestionResult result = ingestSafely(source);
            statuses.add(new SourceIngestStatus(
                    result.getSourceName(),
                    result.isSuccess(),
                    result.getArticles().size(),
                    result.getErrors()
            ));
            if (result.isSuccess()) {
                allArticles.addAll(result.getArticles());
            }
        }

        List<UnifiedStoryEntity> existing = storyRepository.findAll();
        List<UnifiedStoryEntity> merged = deduplicationService.merge(existing, allArticles);

        storyRepository.deleteAll();
        storyRepository.flush();
        storyRepository.saveAll(merged);

        log.info("Ingestion refresh complete: {} sources, {} stories", statuses.size(), merged.size());
        return new IngestStatusResponse(merged.size(), statuses);
    }

    private SourceIngestionResult ingestSafely(NewsSource source) {
        try {
            return source.ingest();
        } catch (Exception ex) {
            log.error("Source {} failed: {}", source.sourceName(), ex.getMessage());
            return SourceIngestionResult.failed(source.sourceName(), ex.getMessage());
        }
    }
}
