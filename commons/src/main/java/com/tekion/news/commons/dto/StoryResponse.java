package com.tekion.news.commons.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class StoryResponse {

    private String storyId;
    private String title;
    private String summary;
    private Instant publishedAt;
    private String category;
    private List<AttributionResponse> attributions = new ArrayList<>();

    public String getStoryId() {
        return storyId;
    }

    public void setStoryId(String storyId) {
        this.storyId = storyId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public List<AttributionResponse> getAttributions() {
        return attributions;
    }

    public void setAttributions(List<AttributionResponse> attributions) {
        this.attributions = attributions;
    }
}
