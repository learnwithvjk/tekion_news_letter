package com.tekion.news.ingestion.model;

import java.time.Instant;

public class NormalizedArticle {

    private final String sourceArticleId;
    private final String title;
    private final String summary;
    private final String sourceName;
    private final Instant publishedAt;
    private final String url;
    private final String category;

    public NormalizedArticle(
            String sourceArticleId,
            String title,
            String summary,
            String sourceName,
            Instant publishedAt,
            String url,
            String category
    ) {
        this.sourceArticleId = sourceArticleId;
        this.title = title;
        this.summary = summary;
        this.sourceName = sourceName;
        this.publishedAt = publishedAt;
        this.url = url;
        this.category = category;
    }

    public String getSourceArticleId() {
        return sourceArticleId;
    }

    public String getTitle() {
        return title;
    }

    public String getSummary() {
        return summary;
    }

    public String getSourceName() {
        return sourceName;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public String getUrl() {
        return url;
    }

    public String getCategory() {
        return category;
    }
}
