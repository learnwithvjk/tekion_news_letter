package com.tekion.news.commons.dto;

import java.util.ArrayList;
import java.util.List;

public class SourceIngestStatus {

    private String sourceName;
    private boolean success;
    private int articlesIngested;
    private List<String> errors = new ArrayList<>();

    public SourceIngestStatus() {
    }

    public SourceIngestStatus(String sourceName, boolean success, int articlesIngested, List<String> errors) {
        this.sourceName = sourceName;
        this.success = success;
        this.articlesIngested = articlesIngested;
        this.errors = errors != null ? errors : new ArrayList<>();
    }

    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public int getArticlesIngested() {
        return articlesIngested;
    }

    public void setArticlesIngested(int articlesIngested) {
        this.articlesIngested = articlesIngested;
    }

    public List<String> getErrors() {
        return errors;
    }

    public void setErrors(List<String> errors) {
        this.errors = errors;
    }
}
