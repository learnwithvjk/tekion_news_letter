package com.tekion.news.ingestion.source;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tekion.news.ingestion.model.NormalizedArticle;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NewsSourceNormalizationTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void techCrunchMapsJsonSchemaA() {
        SourceIngestionResult result = new TechCrunchJsonSource(objectMapper).ingest();

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getArticles()).hasSize(2);
        assertThat(result.getErrors()).isNotEmpty();
        NormalizedArticle article = result.getArticles().get(0);
        assertThat(article.getSourceName()).isEqualTo("TechCrunch");
        assertThat(article.getTitle()).contains("AI chip");
        assertThat(article.getUrl()).startsWith("https://techcrunch.example/");
    }

    @Test
    void apMapsJsonSchemaB() {
        SourceIngestionResult result = new ApJsonSource(objectMapper).ingest();

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getArticles()).hasSize(2);
        assertThat(result.getErrors()).anyMatch(error -> error.contains("publishedEpochMs"));
        assertThat(result.getArticles())
                .extracting(NormalizedArticle::getSourceArticleId)
                .contains("ap-2001", "ap-2002");
    }

    @Test
    void bloombergMapsCsvSchemaC() {
        SourceIngestionResult result = new BloombergCsvSource().ingest();

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getArticles()).hasSize(2);
        assertThat(result.getErrors()).anyMatch(error -> error.contains("headline_text"));
    }

    @Test
    void marketWatchMapsCsvSchemaD() {
        SourceIngestionResult result = new MarketWatchCsvSource().ingest();

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getArticles()).hasSize(2);
        assertThat(result.getErrors()).isNotEmpty();
        assertThat(result.getArticles().get(0).getSourceName()).isEqualTo("MarketWatch");
    }

    @Test
    void reutersMapsTxtSchemaE() {
        SourceIngestionResult result = new ReutersTxtSource().ingest();

        assertThat(result.isSuccess())
                .withFailMessage("errors=%s", result.getErrors())
                .isTrue();
        assertThat(result.getArticles())
                .withFailMessage("errors=%s", result.getErrors())
                .hasSize(2);
        assertThat(result.getErrors()).anyMatch(error -> error.contains("TITLE"));
        assertThat(result.getArticles().get(0).getCategory()).isEqualTo("tech");
    }
}
