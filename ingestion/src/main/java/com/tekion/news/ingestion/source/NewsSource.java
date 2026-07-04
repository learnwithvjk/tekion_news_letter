package com.tekion.news.ingestion.source;

public interface NewsSource {

    String sourceName();

    SourceIngestionResult ingest();
}
