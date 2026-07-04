package com.tekion.news.controller.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class SqliteDataSourceConfig {

    @Bean
    public DataSource dataSource(
            @Value("${spring.datasource.url}") String url,
            @Value("${spring.datasource.driver-class-name}") String driverClassName
    ) throws IOException {
        ensureSqliteParentDirectory(url);
        return DataSourceBuilder.create()
                .url(url)
                .driverClassName(driverClassName)
                .build();
    }

    static void ensureSqliteParentDirectory(String jdbcUrl) throws IOException {
        if (!jdbcUrl.startsWith("jdbc:sqlite:")) {
            return;
        }
        String pathPart = jdbcUrl.substring("jdbc:sqlite:".length());
        if (pathPart.startsWith("file:") || pathPart.contains("mode=memory") || pathPart.equals(":memory:")) {
            return;
        }
        Path dbPath = Path.of(pathPart).toAbsolutePath().normalize();
        Path parent = dbPath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }
}
