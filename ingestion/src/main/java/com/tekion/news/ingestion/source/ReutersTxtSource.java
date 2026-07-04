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
public class ReutersTxtSource implements NewsSource {

    public static final String SOURCE_NAME = "Reuters";
    private static final String RESOURCE = "sources/reuters.txt";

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

            int index = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                index++;
                try {
                    String[] cols = line.split("\\|", -1);
                    if (cols.length < 6) {
                        errors.add("Record " + index + ": expected 6 pipe-delimited fields");
                        continue;
                    }
                    String title = cols[1];
                    if (SourceSupport.isBlank(title)) {
                        errors.add("Record " + index + ": missing TITLE");
                        continue;
                    }
                    articles.add(new NormalizedArticle(
                            cols[0].trim(),
                            title.trim(),
                            cols[2].trim(),
                            SOURCE_NAME,
                            SourceSupport.parseRfc1123(cols[3].trim()),
                            cols[4].trim(),
                            cols[5].trim()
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
