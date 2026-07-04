package com.tekion.news.ingestion.source;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tekion.news.ingestion.model.NormalizedArticle;
import com.tekion.news.ingestion.source.support.SourceSupport;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TechCrunchJsonSource implements NewsSource {

    public static final String SOURCE_NAME = "TechCrunch";
    private static final String RESOURCE = "sources/techcrunch.json";

    private final ObjectMapper objectMapper;

    public TechCrunchJsonSource(ObjectMapper objectMapper) {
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

            JsonNode items = root.path("articles");
            if (!items.isArray()) {
                return SourceIngestionResult.failed(SOURCE_NAME, "Missing articles array");
            }

            int index = 0;
            for (JsonNode item : items) {
                index++;
                try {
                    String title = text(item, "headline");
                    if (SourceSupport.isBlank(title)) {
                        errors.add("Record " + index + ": missing headline");
                        continue;
                    }
                    articles.add(new NormalizedArticle(
                            text(item, "id"),
                            title.trim(),
                            text(item, "abstract"),
                            SOURCE_NAME,
                            SourceSupport.parseIsoInstant(text(item, "published_at")),
                            text(item, "link"),
                            text(item, "section")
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
