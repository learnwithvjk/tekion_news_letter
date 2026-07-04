package com.tekion.news.ingestion.source;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tekion.news.ingestion.model.NormalizedArticle;
import com.tekion.news.ingestion.source.support.SourceSupport;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ApJsonSource implements NewsSource {

    public static final String SOURCE_NAME = "AP News";
    private static final String RESOURCE = "sources/ap_news.json";

    private final ObjectMapper objectMapper;

    public ApJsonSource(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String sourceName() {
        return SOURCE_NAME;
    }

    @Override
    public SourceIngestionResult ingest() {
        try {
            JsonNode root = objectMapper.readTree(SourceSupport.openClasspath(RESOURCE));
            List<NormalizedArticle> articles = new ArrayList<>();
            List<String> errors = new ArrayList<>();

            JsonNode items = root.path("results");
            if (!items.isArray()) {
                return SourceIngestionResult.failed(SOURCE_NAME, "Missing results array");
            }

            int index = 0;
            for (JsonNode item : items) {
                index++;
                try {
                    String title = text(item, "titleText");
                    if (SourceSupport.isBlank(title)) {
                        errors.add("Record " + index + ": missing titleText");
                        continue;
                    }
                    JsonNode epochNode = item.get("publishedEpochMs");
                    if (epochNode == null || !epochNode.isNumber()) {
                        errors.add("Record " + index + ": publishedEpochMs must be numeric");
                        continue;
                    }
                    articles.add(new NormalizedArticle(
                            text(item, "articleId"),
                            title.trim(),
                            text(item, "summaryText"),
                            SOURCE_NAME,
                            SourceSupport.parseEpochMillis(epochNode.asLong()),
                            text(item, "canonicalUrl"),
                            text(item, "topicCode")
                    ));
                } catch (Exception ex) {
                    errors.add("Record " + index + ": " + ex.getMessage());
                }
            }
            return SourceIngestionResult.ok(SOURCE_NAME, articles, errors);
        } catch (Exception ex) {
            return SourceIngestionResult.failed(SOURCE_NAME, ex.getMessage());
        }
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value == null || value.isNull() ? null : value.asText();
    }
}
