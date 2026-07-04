package com.tekion.news.ingestion.source;

import com.tekion.news.ingestion.model.NormalizedArticle;

import java.util.ArrayList;
import java.util.List;

public class SourceIngestionResult {

    private final String sourceName;
    private final boolean success;
    private final List<NormalizedArticle> articles;
    private final List<String> errors;

    public SourceIngestionResult(
            String sourceName,
            boolean success,
            List<NormalizedArticle> articles,
            List<String> errors
    ) {
        this.sourceName = sourceName;
        this.success = success;
        this.articles = articles != null ? articles : List.of();
        this.errors = errors != null ? errors : List.of();
    }

    public static SourceIngestionResult ok(String sourceName, List<NormalizedArticle> articles, List<String> errors) {
        return new SourceIngestionResult(sourceName, true, articles, errors);
    }

    public static SourceIngestionResult failed(String sourceName, String error) {
        List<String> errors = new ArrayList<>();
        errors.add(error);
        return new SourceIngestionResult(sourceName, false, List.of(), errors);
    }

    public String getSourceName() {
        return sourceName;
    }

    public boolean isSuccess() {
        return success;
    }

    public List<NormalizedArticle> getArticles() {
        return articles;
    }

    public List<String> getErrors() {
        return errors;
    }
}
