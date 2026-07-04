package com.tekion.news.commons.dto;

import java.util.ArrayList;
import java.util.List;

public class IngestStatusResponse {

    private int totalStories;
    private List<SourceIngestStatus> sources = new ArrayList<>();

    public IngestStatusResponse() {
    }

    public IngestStatusResponse(int totalStories, List<SourceIngestStatus> sources) {
        this.totalStories = totalStories;
        this.sources = sources != null ? sources : new ArrayList<>();
    }

    public int getTotalStories() {
        return totalStories;
    }

    public void setTotalStories(int totalStories) {
        this.totalStories = totalStories;
    }

    public List<SourceIngestStatus> getSources() {
        return sources;
    }

    public void setSources(List<SourceIngestStatus> sources) {
        this.sources = sources;
    }
}
