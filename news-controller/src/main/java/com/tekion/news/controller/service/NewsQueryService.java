package com.tekion.news.controller.service;

import com.tekion.news.commons.dto.StoryResponse;
import com.tekion.news.commons.mapper.StoryMapper;
import com.tekion.news.commons.model.UnifiedStoryEntity;
import com.tekion.news.commons.repository.UnifiedStoryRepository;
import com.tekion.news.controller.web.StoryNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NewsQueryService {

    private final UnifiedStoryRepository storyRepository;

    public NewsQueryService(UnifiedStoryRepository storyRepository) {
        this.storyRepository = storyRepository;
    }

    @Transactional(readOnly = true)
    public List<StoryResponse> listStories(String source, String category) {
        List<UnifiedStoryEntity> stories;
        boolean hasSource = source != null && !source.isBlank();
        boolean hasCategory = category != null && !category.isBlank();

        if (hasSource && hasCategory) {
            stories = storyRepository.findBySourceNameAndCategoryOrderByPublishedAtDesc(source.trim(), category.trim());
        } else if (hasSource) {
            stories = storyRepository.findBySourceNameOrderByPublishedAtDesc(source.trim());
        } else if (hasCategory) {
            stories = storyRepository.findByCategoryIgnoreCaseOrderByPublishedAtDesc(category.trim());
        } else {
            stories = storyRepository.findAllByOrderByPublishedAtDesc();
        }
        return StoryMapper.toResponses(stories);
    }

    @Transactional(readOnly = true)
    public StoryResponse getStory(String storyId) {
        return storyRepository.findById(storyId)
                .map(StoryMapper::toResponse)
                .orElseThrow(() -> new StoryNotFoundException(storyId));
    }
}
