package com.tekion.news.commons.mapper;

import com.tekion.news.commons.dto.AttributionResponse;
import com.tekion.news.commons.dto.StoryResponse;
import com.tekion.news.commons.model.SourceAttributionEntity;
import com.tekion.news.commons.model.UnifiedStoryEntity;

import java.util.List;

public final class StoryMapper {

    private StoryMapper() {
    }

    public static StoryResponse toResponse(UnifiedStoryEntity entity) {
        StoryResponse response = new StoryResponse();
        response.setStoryId(entity.getStoryId());
        response.setTitle(entity.getTitle());
        response.setSummary(entity.getSummary());
        response.setPublishedAt(entity.getPublishedAt());
        response.setCategory(entity.getCategory());
        response.setAttributions(entity.getAttributions().stream().map(StoryMapper::toAttribution).toList());
        return response;
    }

    public static List<StoryResponse> toResponses(List<UnifiedStoryEntity> entities) {
        return entities.stream().map(StoryMapper::toResponse).toList();
    }

    private static AttributionResponse toAttribution(SourceAttributionEntity entity) {
        return new AttributionResponse(
                entity.getSourceName(),
                entity.getSourceArticleId(),
                entity.getUrl(),
                entity.getOriginalTitle()
        );
    }
}
