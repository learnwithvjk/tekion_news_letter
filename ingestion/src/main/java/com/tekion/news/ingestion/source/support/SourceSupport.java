package com.tekion.news.ingestion.source.support;

import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class SourceSupport {

    private SourceSupport() {
    }

    public static InputStream openClasspath(String path) throws IOException {
        return new ClassPathResource(path).getInputStream();
    }

    public static String readClasspath(String path) throws IOException {
        try (InputStream in = openClasspath(path)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public static Instant parseIsoInstant(String value) {
        return Instant.parse(value.trim());
    }

    public static Instant parseEpochMillis(long epochMillis) {
        return Instant.ofEpochMilli(epochMillis);
    }

    public static Instant parseRfc1123(String value) {
        return ZonedDateTime.parse(value.trim(), DateTimeFormatter.RFC_1123_DATE_TIME.withLocale(Locale.ENGLISH))
                .toInstant();
    }
}
