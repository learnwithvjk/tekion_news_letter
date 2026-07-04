package com.tekion.news.ingestion.config;

import com.tekion.news.ingestion.service.IngestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class IngestionStartupRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(IngestionStartupRunner.class);

    private final IngestionService ingestionService;
    private final boolean autoIngestOnStartup;

    public IngestionStartupRunner(
            IngestionService ingestionService,
            @Value("${news.ingestion.auto-ingest-on-startup:true}") boolean autoIngestOnStartup
    ) {
        this.ingestionService = ingestionService;
        this.autoIngestOnStartup = autoIngestOnStartup;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!autoIngestOnStartup) {
            log.info("Auto-ingest on startup is disabled");
            return;
        }
        log.info("Running startup ingestion");
        ingestionService.refresh();
    }
}
