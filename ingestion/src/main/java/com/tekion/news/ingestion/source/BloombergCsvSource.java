package com.tekion.news.ingestion.source;

import com.tekion.news.ingestion.model.NormalizedArticle;
import com.tekion.news.ingestion.source.support.SourceSupport;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class BloombergCsvSource implements NewsSource {

    public static final String SOURCE_NAME = "Bloomberg";
    private static final String RESOURCE = "sources/bloomberg.csv";

    @Override
    public String sourceName() {
        return SOURCE_NAME;
    }

    @Override
    public SourceIngestionResult ingest() {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(SourceSupport.openClasspath(RESOURCE), StandardCharsets.UTF_8))) {
            List<NormalizedArticle> articles = new ArrayList<>();
            List<String> errors = new ArrayList<>();

            String header = reader.readLine();
            if (header == null) {
                return SourceIngestionResult.failed(SOURCE_NAME, "Empty CSV file");
            }

            int index = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                index++;
                if (line.isBlank()) {
                    continue;
                }
                try {
                    String[] cols = line.split(",", -1);
                    if (cols.length < 7) {
                        errors.add("Record " + index + ": expected 7 columns");
                        continue;
                    }
                    String title = cols[1];
                    if (SourceSupport.isBlank(title)) {
                        errors.add("Record " + index + ": missing headline_text");
                        continue;
                    }
                    articles.add(new NormalizedArticle(
                            cols[0].trim(),
                            title.trim(),
                            cols[2].trim(),
                            SOURCE_NAME,
                            SourceSupport.parseEpochMillis(Long.parseLong(cols[4].trim())),
                            cols[5].trim(),
                            cols[6].trim()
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
}
