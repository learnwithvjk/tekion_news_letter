package com.tekion.news.commons.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "unified_stories")
public class UnifiedStoryEntity {

    @Id
    @Column(name = "story_id")
    private String storyId;

    @Column(nullable = false)
    private String title;

    @Column(length = 4000)
    private String summary;

    @Column(name = "published_at", nullable = false)
    private Instant publishedAt;

    private String category;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "story", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<SourceAttributionEntity> attributions = new ArrayList<>();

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

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<SourceAttributionEntity> getAttributions() {
        return attributions;
    }

    public void setAttributions(List<SourceAttributionEntity> attributions) {
        this.attributions = attributions;
    }

    public void addAttribution(SourceAttributionEntity attribution) {
        attributions.add(attribution);
        attribution.setStory(this);
    }
}
