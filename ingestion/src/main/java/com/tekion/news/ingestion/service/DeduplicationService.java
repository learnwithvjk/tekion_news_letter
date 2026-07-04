package com.tekion.news.ingestion.service;

import com.tekion.news.commons.model.SourceAttributionEntity;
import com.tekion.news.commons.model.UnifiedStoryEntity;
import com.tekion.news.ingestion.model.NormalizedArticle;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DeduplicationService {

    static final double SIMILARITY_THRESHOLD = 0.8;

    private static final Set<String> STOPWORDS = Set.of(
            "a", "an", "the", "of", "for", "and", "or", "to", "in", "on", "at", "by", "with"
    );

    public List<UnifiedStoryEntity> merge(
            List<UnifiedStoryEntity> existingStories,
            List<NormalizedArticle> incomingArticles
    ) {
        Map<String, UnifiedStoryEntity> storiesById = new LinkedHashMap<>();
        for (UnifiedStoryEntity story : existingStories) {
            storiesById.put(story.getStoryId(), copyStory(story));
        }

        for (NormalizedArticle article : incomingArticles) {
            Optional<UnifiedStoryEntity> match = findMatch(storiesById.values().stream().toList(), article);
            if (match.isPresent()) {
                mergeInto(match.get(), article);
            } else {
                UnifiedStoryEntity created = createStory(article);
                storiesById.put(created.getStoryId(), created);
            }
        }
        return new ArrayList<>(storiesById.values());
    }

    Optional<UnifiedStoryEntity> findMatch(List<UnifiedStoryEntity> stories, NormalizedArticle article) {
        String normalizedUrl = normalizeUrl(article.getUrl());
        for (UnifiedStoryEntity story : stories) {
            for (SourceAttributionEntity attribution : story.getAttributions()) {
                if (normalizedUrl.equals(normalizeUrl(attribution.getUrl()))) {
                    return Optional.of(story);
                }
            }
        }

        Set<String> articleTokens = tokens(fingerprint(article.getTitle()));
        UnifiedStoryEntity best = null;
        double bestScore = 0.0;
        for (UnifiedStoryEntity story : stories) {
            double score = jaccard(articleTokens, tokens(fingerprint(story.getTitle())));
            if (score >= SIMILARITY_THRESHOLD && score > bestScore) {
                bestScore = score;
                best = story;
            }
        }
        return Optional.ofNullable(best);
    }

    private void mergeInto(UnifiedStoryEntity story, NormalizedArticle article) {
        boolean alreadyAttributed = story.getAttributions().stream().anyMatch(attr ->
                attr.getSourceName().equalsIgnoreCase(article.getSourceName())
                        && attr.getSourceArticleId().equals(article.getSourceArticleId())
        );
        if (!alreadyAttributed) {
            story.addAttribution(toAttribution(article));
        }

        if (article.getTitle() != null && article.getTitle().length() > story.getTitle().length()) {
            story.setTitle(article.getTitle());
        }
        if (article.getSummary() != null
                && (story.getSummary() == null || article.getSummary().length() > story.getSummary().length())) {
            story.setSummary(article.getSummary());
        }
        if (article.getPublishedAt() != null
                && (story.getPublishedAt() == null || article.getPublishedAt().isAfter(story.getPublishedAt()))) {
            story.setPublishedAt(article.getPublishedAt());
        }
        if (story.getCategory() == null && article.getCategory() != null) {
            story.setCategory(article.getCategory());
        }
        story.setUpdatedAt(Instant.now());
    }

    private UnifiedStoryEntity createStory(NormalizedArticle article) {
        UnifiedStoryEntity story = new UnifiedStoryEntity();
        story.setStoryId(storyIdFor(article));
        story.setTitle(article.getTitle());
        story.setSummary(article.getSummary());
        story.setPublishedAt(article.getPublishedAt());
        story.setCategory(article.getCategory());
        story.setUpdatedAt(Instant.now());
        story.addAttribution(toAttribution(article));
        return story;
    }

    private UnifiedStoryEntity copyStory(UnifiedStoryEntity source) {
        UnifiedStoryEntity copy = new UnifiedStoryEntity();
        copy.setStoryId(source.getStoryId());
        copy.setTitle(source.getTitle());
        copy.setSummary(source.getSummary());
        copy.setPublishedAt(source.getPublishedAt());
        copy.setCategory(source.getCategory());
        copy.setUpdatedAt(source.getUpdatedAt());
        for (SourceAttributionEntity attribution : source.getAttributions()) {
            SourceAttributionEntity attrCopy = new SourceAttributionEntity();
            attrCopy.setSourceName(attribution.getSourceName());
            attrCopy.setSourceArticleId(attribution.getSourceArticleId());
            attrCopy.setUrl(attribution.getUrl());
            attrCopy.setOriginalTitle(attribution.getOriginalTitle());
            copy.addAttribution(attrCopy);
        }
        return copy;
    }

    private static SourceAttributionEntity toAttribution(NormalizedArticle article) {
        SourceAttributionEntity attribution = new SourceAttributionEntity();
        attribution.setSourceName(article.getSourceName());
        attribution.setSourceArticleId(article.getSourceArticleId());
        attribution.setUrl(article.getUrl());
        attribution.setOriginalTitle(article.getTitle());
        return attribution;
    }

    String storyIdFor(NormalizedArticle article) {
        return sha256(fingerprint(article.getTitle()));
    }

    static String fingerprint(String title) {
        if (title == null) {
            return "";
        }
        String normalized = title.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();
        return Arrays.stream(normalized.split(" "))
                .filter(token -> !token.isBlank())
                .filter(token -> !STOPWORDS.contains(token))
                .collect(Collectors.joining(" "));
    }

    static String normalizeUrl(String url) {
        if (url == null || url.isBlank()) {
            return "";
        }
        try {
            URI uri = URI.create(url.trim());
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            String path = uri.getPath() == null ? "" : uri.getPath();
            if (path.endsWith("/") && path.length() > 1) {
                path = path.substring(0, path.length() - 1);
            }
            String query = uri.getQuery();
            if (query != null && !query.isBlank()) {
                String filtered = Arrays.stream(query.split("&"))
                        .filter(part -> !part.toLowerCase(Locale.ROOT).startsWith("utm_"))
                        .collect(Collectors.joining("&"));
                if (!filtered.isBlank()) {
                    return host + path + "?" + filtered;
                }
            }
            return host + path;
        } catch (Exception ex) {
            return url.trim().toLowerCase(Locale.ROOT).replaceAll("/$", "");
        }
    }

    static double jaccard(Set<String> left, Set<String> right) {
        if (left.isEmpty() && right.isEmpty()) {
            return 1.0;
        }
        if (left.isEmpty() || right.isEmpty()) {
            return 0.0;
        }
        Set<String> intersection = new HashSet<>(left);
        intersection.retainAll(right);
        Set<String> union = new HashSet<>(left);
        union.addAll(right);
        return (double) intersection.size() / union.size();
    }

    static Set<String> tokens(String fingerprint) {
        if (fingerprint == null || fingerprint.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(fingerprint.split(" "))
                .filter(token -> !token.isBlank())
                .collect(Collectors.toSet());
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash).substring(0, 16);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
