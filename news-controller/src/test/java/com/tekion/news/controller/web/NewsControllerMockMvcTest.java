package com.tekion.news.controller.web;

import com.tekion.news.commons.model.SourceAttributionEntity;
import com.tekion.news.commons.model.UnifiedStoryEntity;
import com.tekion.news.commons.repository.UnifiedStoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class NewsControllerMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UnifiedStoryRepository storyRepository;

    @BeforeEach
    void setUp() {
        storyRepository.deleteAll();

        UnifiedStoryEntity story = new UnifiedStoryEntity();
        story.setStoryId("story-1");
        story.setTitle("AI chip breakthrough accelerates training");
        story.setSummary("Summary");
        story.setCategory("tech");
        story.setPublishedAt(Instant.parse("2026-07-01T10:00:00Z"));
        story.setUpdatedAt(Instant.parse("2026-07-01T10:00:00Z"));

        SourceAttributionEntity attribution = new SourceAttributionEntity();
        attribution.setSourceName("TechCrunch");
        attribution.setSourceArticleId("tc-1");
        attribution.setUrl("https://tc.example/ai");
        attribution.setOriginalTitle("AI chip breakthrough accelerates training");
        story.addAttribution(attribution);

        storyRepository.save(story);
    }

    @Test
    void listsNews() throws Exception {
        mockMvc.perform(get("/api/news"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].storyId").value("story-1"));
    }

    @Test
    void filtersBySource() throws Exception {
        mockMvc.perform(get("/api/news").param("source", "TechCrunch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/news").param("source", "Reuters"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void returnsDetailWithAttributions() throws Exception {
        mockMvc.perform(get("/api/news/story-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("AI chip breakthrough accelerates training"))
                .andExpect(jsonPath("$.attributions", hasSize(1)))
                .andExpect(jsonPath("$.attributions[0].sourceName").value("TechCrunch"));
    }

    @Test
    void returns404ForUnknownStory() throws Exception {
        mockMvc.perform(get("/api/news/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.storyId").value("missing"));
    }
}
