# Multi-source News Aggregator

Java 17 multi-module Spring Boot system that ingests news from multiple mock sources (different JSON/CSV/TXT schemas), normalizes and deduplicates into **SQLite**, and exposes a unified REST API.

## Modules

| Module | Status | Port | Role |
|--------|--------|------|------|
| `commons` | **done** | — | Shared JPA entities, repositories, DTOs |
| `ingestion` | **done** | **8081** | Write-path: ingest, normalize, dedupe, persist |
| `news-controller` | **done** | **8080** | Read-path: list/filter/sort/detail API |

`ingestion` and `news-controller` run as **independent** Spring Boot apps and share one SQLite file.

## Requirements

- Java 17
- Maven 3.9+

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
```

## Architecture

```
Mock files (JSON/CSV/TXT)
        │
        ▼
  ingestion (8081)  ──writes──►  SQLite (data/news.db)
                                      │
                                      ▼
                            news-controller (8080)
                                      │
                                      ▼
                              GET /api/news...
```

## Shared data model (`commons`)

- **`UnifiedStoryEntity`** — presented story after deduplication
  - `storyId`, `title`, `summary`, `publishedAt`, `category`, `updatedAt`
  - one-to-many `attributions`
- **`SourceAttributionEntity`** — per-source reference kept when stories merge
  - `sourceName`, `sourceArticleId`, `url`, `originalTitle`

## SQLite

- Default path from each module directory: `../data/news.db` (repo-root `data/news.db`)
- Prefer an absolute URL when running both apps:

```bash
export SPRING_DATASOURCE_URL=jdbc:sqlite:/absolute/path/to/Tekon_news_letter/data/news.db
```

- Ingestion is the only writer; news-controller is read-only.
- Schema managed by Hibernate (`ddl-auto=update`).

## How to run

Build once:

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
mvn install -DskipTests
```

Terminal 1 — ingestion:

```bash
export SPRING_DATASOURCE_URL=jdbc:sqlite:$PWD/data/news.db
mvn -f ingestion/pom.xml spring-boot:run
```

Terminal 2 — news-controller:

```bash
export SPRING_DATASOURCE_URL=jdbc:sqlite:$PWD/data/news.db
mvn -f news-controller/pom.xml spring-boot:run
```

Ingestion auto-loads all mock sources on startup.

### Example API calls

```bash
# Refresh sources (ingestion)
curl -X POST http://localhost:8081/api/ingest/refresh

# List all stories (newest first)
curl http://localhost:8080/api/news

# Filter by source / category
curl "http://localhost:8080/api/news?source=TechCrunch"
curl "http://localhost:8080/api/news?category=tech"

# Story detail with attributions
curl http://localhost:8080/api/news/{storyId}
```

## Mock sources (different schemas)

| Source | File | Format | Schema |
|--------|------|--------|--------|
| TechCrunch | `ingestion/.../sources/techcrunch.json` | JSON | `articles[]`: `id`, `headline`, `abstract`, `published_at` (ISO), `link`, `section` |
| AP News | `ap_news.json` | JSON | `results[]`: `articleId`, `titleText`, `summaryText`, `publishedEpochMs`, `canonicalUrl`, `topicCode` |
| Bloomberg | `bloomberg.csv` | CSV | `story_id`, `headline_text`, `blurb`, `outlet`, `ts_epoch_ms`, `url`, `topic` |
| MarketWatch | `marketwatch.csv` | CSV | `ID`, `Title`, `Description`, `SourceName`, `Published` (ISO), `ArticleURL`, `Category` |
| Reuters | `reuters.txt` | TXT | pipe-delimited: `GUID\|TITLE\|DESC\|PUBDATE_RFC1123\|URL\|CATEGORY` |

Each source has its **own adapter** (`NewsSource`). Same format can have different field layouts.

Overlaps (e.g. “AI chip breakthrough…”) exercise deduplication. Each file includes one malformed row that is skipped and reported in refresh `errors`.

## Normalization strategy

Each adapter maps only its schema into `NormalizedArticle` (`sourceArticleId`, `title`, `summary`, `sourceName`, `publishedAt` as `Instant`, `url`, `category`). Invalid records are skipped without failing the whole source.

## Deduplication strategy

1. Exact **URL match** after normalization (lowercase host/path, strip trailing `/`, drop `utm_*` query params).
2. Else **title fingerprint**: lowercase, strip punctuation, remove stopwords.
3. **Near-duplicate** if token Jaccard similarity ≥ **0.8**.
4. On merge: append `SourceAttribution`; keep longest title/summary; `publishedAt` = **latest** among sources.

Verified behavior: “AI chip breakthrough accelerates training” merges **4 attributions** (TechCrunch, AP News, Bloomberg, Reuters).

## Error handling

- Per-source isolation: one source failure does not block others.
- Per-record validation: missing title / bad dates are reported in ingest status.
- Presentation API: `404` for unknown `storyId`; empty list when filters match nothing.

## Tests

```bash
mvn test
```

| Module | Tests |
|--------|------:|
| commons | 7 |
| ingestion | 11 |
| news-controller | 10 |
| **Total** | **28** |

## Assumptions

- Mock file sources only (no live news APIs).
- Single SQLite file; one ingestion writer process.
- Sort is recency (newest first) only.
- Dedup uses deterministic string similarity, not ML embeddings.

## Limitations

- No authentication or UI.
- No durable migration tooling (Hibernate `ddl-auto=update`).
- SQLite is not ideal for high concurrent write load.
- Near-duplicate threshold (0.8) is heuristic and may miss paraphrases.

## Project layout

```
news-aggregator/
  pom.xml
  commons/
  ingestion/
  news-controller/
  data/news.db          # created at runtime
  README.md
```
