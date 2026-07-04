# Multi-source News Aggregator

Java 17 multi-module Spring Boot system that ingests news from multiple mock sources, normalizes and deduplicates into SQLite, and exposes a unified REST API.

## Modules

| Module | Status | Role |
|--------|--------|------|
| `commons` | **done** | Shared JPA entities, repositories, DTOs |
| `ingestion` | pending | Write-path: ingest, normalize, dedupe, persist |
| `news-controller` | pending | Read-path: list/filter/sort/detail API |

## Requirements

- Java 17
- Maven 3.9+

## Shared data model (`commons`)

- **`UnifiedStoryEntity`** — presented story after deduplication
  - `storyId`, `title`, `summary`, `publishedAt`, `category`, `updatedAt`
  - one-to-many `attributions`
- **`SourceAttributionEntity`** — per-source reference kept when stories merge
  - `sourceName`, `sourceArticleId`, `url`, `originalTitle`
  - unique on `(sourceName, sourceArticleId)`

Repositories:

- `UnifiedStoryRepository` — list by recency, filter by category and/or source, lookup by attribution URL
- `SourceAttributionRepository` — lookup by source + article id

Shared DTOs: `StoryResponse`, `AttributionResponse`, `IngestStatusResponse`, `SourceIngestStatus`.

## SQLite assumptions

- Both runnable apps (ingestion, news-controller) will share **one SQLite file**.
- Default path (planned): `data/news.db` at the repo root, overridable with `NEWS_DB_PATH`.
- Ingestion is the only writer; news-controller is read-only.
- Schema is managed by Hibernate (`ddl-auto=update` in apps).

## Build / test (commons)

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
mvn -pl commons -am test
```

Expected: **7 tests**, all passing (repository save/load, recency sort, category/source filters, mapper).

## Project layout (current)

```
news-aggregator/
  pom.xml                 # parent (Java 17, Spring Boot 3.2)
  commons/                # shared library (jar)
  README.md
```

`ingestion` and `news-controller` modules are next.
