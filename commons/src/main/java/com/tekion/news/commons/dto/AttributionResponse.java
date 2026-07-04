package com.tekion.news.commons.dto;

public class AttributionResponse {

    private String sourceName;
    private String sourceArticleId;
    private String url;
    private String originalTitle;

    public AttributionResponse() {
    }

    public AttributionResponse(String sourceName, String sourceArticleId, String url, String originalTitle) {
        this.sourceName = sourceName;
        this.sourceArticleId = sourceArticleId;
        this.url = url;
        this.originalTitle = originalTitle;
    }

    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public String getSourceArticleId() {
        return sourceArticleId;
    }

    public void setSourceArticleId(String sourceArticleId) {
        this.sourceArticleId = sourceArticleId;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getOriginalTitle() {
        return originalTitle;
    }

    public void setOriginalTitle(String originalTitle) {
        this.originalTitle = originalTitle;
    }
}
