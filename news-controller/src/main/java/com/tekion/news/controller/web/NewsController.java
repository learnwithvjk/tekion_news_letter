package com.tekion.news.controller.web;

import com.tekion.news.commons.dto.StoryResponse;
import com.tekion.news.controller.service.NewsQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsQueryService newsQueryService;

    public NewsController(NewsQueryService newsQueryService) {
        this.newsQueryService = newsQueryService;
    }

    @GetMapping
    public List<StoryResponse> listNews(
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "recency") String sort
    ) {
        if (!"recency".equalsIgnoreCase(sort)) {
            throw new IllegalArgumentException("Only sort=recency is supported");
        }
        return newsQueryService.listStories(source, category);
    }

    @GetMapping("/{storyId}")
    public StoryResponse getNews(@PathVariable String storyId) {
        return newsQueryService.getStory(storyId);
    }
}
