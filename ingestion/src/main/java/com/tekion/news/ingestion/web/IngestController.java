package com.tekion.news.ingestion.web;

import com.tekion.news.commons.dto.IngestStatusResponse;
import com.tekion.news.ingestion.service.IngestionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ingest")
public class IngestController {

    private final IngestionService ingestionService;

    public IngestController(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping("/refresh")
    public IngestStatusResponse refresh() {
        return ingestionService.refresh();
    }
}
