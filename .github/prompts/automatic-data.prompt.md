# Wheres: Automatic Data Generation Strategy

## Context

### What Wheres Is Today
A neighborhood-based discovery platform (Spring Boot + Angular + Elasticsearch + Mapbox) with **100% user-generated content**. Users can create/discover places, events, services, products, communities, posts, alerts. The app has a sophisticated feed system (Following/Neighborhood/Discover), live map, search, reviews, and social features.

**The problem:** Zero external data sources. No scrapers, importers, or scheduled data jobs. Every piece of content requires a human to manually create it. Uri Levine's direct feedback: **this model doesn't work for cold start**.

### Uri Levine's Pyramid (Waze lesson)
- **99% automatic** — GPS data generated passively by every driver
- **0.9% reactive** — micro-confirmations ("is this road closed?")
- **0.1% active** — user reports (already built in Wheres)

**The question:** What is the "GPS" of neighborhood discovery?

---

## The Answer: Existing Structured Data IS the GPS

For Waze, GPS signals existed universally and passively. For neighborhood discovery, **the structured data that already exists about every neighborhood on Earth** is the equivalent: business registries, mapping databases, event platforms, government open data. These exist whether or not anyone uses Wheres.

---

## The Pyramid for Wheres

### 99% — Automatic Ingestion (3 layers)

#### Layer A: Bulk POI Import (the cold-start killer)

| Source | Cost | What it gives | Entity | Priority |
|--------|------|---------------|--------|----------|
| **Overture Maps Foundation** | FREE (open data by Meta/Microsoft/Amazon/TomTom) | 60M+ POIs: names, categories, addresses, coordinates, hours, websites | Place | **P0** |
| **Eventbrite API** | Free tier (1000 req/day) | Events with dates, venues, categories, descriptions | Event | **P0** |
| **Google Places API (New)** | ~$17/1000 requests | High-quality enrichment: photos, phone, hours, reviews | Place (enrichment) | P1 |
| **OpenStreetMap** | FREE | Supplemental POIs, especially parks, public spaces | Place | P1 |
| **Meetup API** | Free tier | Community/recurring events | Event, Activity | P2 |
| **Government open data** | FREE | Business licenses, permits, construction | Place, Alert | P3 |
| **Local news RSS** | FREE | What's happening (needs NLP) | Alert, Post | P3 |

**Start with Overture Maps** — it solves the empty map problem in one import, zero cost. Then Eventbrite for events.

#### Layer B: Web Scraping of Place Websites (the deep enrichment layer)

After importing places from Overture Maps (which includes website URLs), **crawl those websites** to extract services, events, menus, products, prices — data that no POI database has.

**2-stage extraction pipeline:**

1. **Structured data first (free):** Parse JSON-LD (schema.org), OpenGraph, microdata from HTML. ~20-25% of business websites have this, especially restaurants on platforms like iFood, Toast, Squarespace. Zero LLM cost.

2. **LLM extraction fallback:** For sites without structured data, strip HTML to clean text, send to Claude Haiku for structured extraction. Returns JSON matching domain schemas (services, events, products, prices).

| Metric | Value |
|--------|-------|
| Sites with useful website URL | ~60-70% of Overture POIs |
| Dead/parked links | ~15-20% of those |
| Sites with JSON-LD (free extraction) | ~20-25% of live sites |
| Sites where LLM extraction works | ~50-60% of remaining |
| **Net usable extraction rate** | **~40-50% of all sites with URLs** |
| LLM cost (Claude Haiku, 10k sites/day) | ~$60-240/month |
| **Brazil caveat** | Rate may be 30-40% — many businesses rely on Instagram/WhatsApp over websites |

**Tech stack:** Jsoup (static HTML), Playwright for Java (JS-rendered SPAs), crawler-commons (robots.txt), Claude Haiku API (extraction).

**Key architecture decision (updated):** Scraped data is persisted directly as real `Service` / `Product` / `Event` entities, owned by the system bot account (`charlotte@wheres.app`). Provenance, deduplication, crawl markers, and confidence are tracked in `ingested_records` with `source=SCRAPED` (including `entity_type=PLACE_CRAWL` for "already crawled" control).

#### Layer C: Social/Messaging Bridges (supplementary)

| Channel | Viability | How it works |
|---------|-----------|--------------|
| **WhatsApp tip line** | Viable (Business API) | Users send tips to Wheres WhatsApp number: "Padaria nova na Rua X". LLM structures the tip. ~$50/month for Business API |
| **Telegram bot** | Viable (free API) | Bot added to neighborhood Telegram groups, listens for keywords ("novo", "abriu", "fechou"), extracts info with LLM. Signal-to-noise ~1-5% |
| **In-app tip reporting** | Simplest, most viable | Freeform text field in Wheres app, LLM structures it into place/event/service data. Builds on existing Post infrastructure |
| ~~Facebook Groups~~ | **Impossible** | API locked since Cambridge Analytica. Cannot read group posts |
| ~~WhatsApp group reading~~ | **Impossible** | No API exists. E2E encryption. ToS violation risk |
| ~~Facebook Pages~~ | Low value | Data overlaps with Overture Maps |

### 0.9% — Reactive Micro-Confirmations

Lightweight one-tap validations from users, NOT content creation:
- "Is this place still open?" (on detail page banner)
- "Is this info correct?" (one-tap on place cards)
- "Still happening?" (for events)
- Confirmation cards in the neighborhood feed
- Freshness decay: data confidence drops over time, triggers confirmation requests to nearby users

### 0.1% — Active Contribution (already built)

Reviews, posts, alerts, place/event creation, community posts. This layer already works.

---

## Architecture: Data Ingestion Pipeline

### New module: `ingestion/`

Following existing DDD pattern:

```
api/src/main/java/com/wheres/api/ingestion/
├── domain/
│   ├── entity/
│   │   ├── IngestedRecord.java          # Tracks every imported record (provenance + dedup)
│   ├── model/
│   │   ├── DataSource.java              # Enum: OVERTURE, EVENTBRITE, GOOGLE_PLACES, OSM, SCRAPED, TIP
│   │   └── IngestionStatus.java         # PENDING, MAPPED, INDEXED, FAILED, DUPLICATE
│   └── repository/
│       └── IngestedRecordRepository.java
├── application/
│   ├── usecase/
│   │   ├── ImportOvertureDataUseCase.java
│   │   ├── SyncEventbriteEventsUseCase.java
│   │   ├── EnrichPlaceFromGoogleUseCase.java
│   │   ├── CrawlPlaceWebsiteUseCase.java        # NEW: fetches + extracts from website
│   │   ├── ExtractStructuredDataUseCase.java     # NEW: JSON-LD/OpenGraph parser
│   │   ├── ExtractWithLlmUseCase.java            # NEW: Claude Haiku fallback
│   │   ├── ProcessTipUseCase.java                # NEW: LLM structures freeform tips
│   │   └── DeduplicateIngestedRecordUseCase.java
│   ├── mapper/
│   │   ├── OvertureToPlaceMapper.java
│   │   └── EventbriteToEventMapper.java
│   └── gateway/
│       ├── OvertureDataGateway.java      # Interface
│       ├── EventbriteGateway.java        # Interface
│       ├── GooglePlacesGateway.java      # Interface
│       ├── WebCrawlerGateway.java        # Interface: fetches HTML from URLs
│       └── LlmExtractionGateway.java    # Interface: sends text to Claude for extraction
└── infrastructure/
    ├── gateway/
    │   ├── OvertureFileClient.java       # Reads GeoParquet from S3
    │   ├── EventbriteApiClient.java      # WebClient (same pattern as MapboxClient)
    │   ├── GooglePlacesApiClient.java
    │   ├── JsoupWebCrawler.java          # Jsoup + crawler-commons (robots.txt)
    │   └── ClaudeExtractionClient.java   # Claude Haiku API for structured extraction
    ├── persistence/
    │   ├── IngestedRecordEntity.java
    │   └── JpaIngestedRecordRepository.java
    └── scheduler/
        ├── OvertureImportScheduler.java  # @Scheduled monthly
        ├── EventbriteSyncScheduler.java  # @Scheduled daily
        └── WebCrawlScheduler.java        # @Scheduled: crawls N place websites/day
```

### Key design: Ingested data flows through EXISTING pipelines

```
[External Source] → [Mapper] → PlaceRepository.save() → PlaceSavedEvent
                                                              ↓
                                              PlaceEventListener → IndexPlaceUseCase → ES
                                                              ↓
                                              Feeds, Map, Search pick it up automatically
```

**Zero changes needed** to search, map, feed, or detail pages. The ingestion pipeline creates domain entities the same way users do, just with a system bot account as owner and a `DataSource` field for provenance.

### IngestedRecord table (provenance + deduplication)

```sql
ingested_records (
    id UUID PRIMARY KEY,
    source VARCHAR(50),          -- OVERTURE, EVENTBRITE, etc.
    external_id VARCHAR(255),    -- Source's own ID
    entity_type VARCHAR(50),     -- PLACE, EVENT
    entity_id UUID,              -- FK to wheres entity
    status VARCHAR(50),          -- MAPPED, DUPLICATE, FAILED
    confidence_score DOUBLE,     -- 0.0-1.0, decays over time
    last_verified_at TIMESTAMP,  -- Last user confirmation
    ingested_at TIMESTAMP,
    raw_data_hash VARCHAR(64),   -- SHA-256 for change detection
    UNIQUE(source, external_id)
)
```

### Deduplication (3-layer)

1. **Exact match**: `(source, external_id)` in ingested_records → update, not create
2. **Geo-name fuzzy match**: ES query for places within 50m with similar name (cross-source dedup)
3. **User-created priority**: User data always wins; ingested record marked DUPLICATE and linked

### Freshness scoring

```
Freshness = base_confidence × time_decay × confirmation_boost

- base_confidence: Overture=0.85, Google=0.95, Eventbrite=0.90, User=1.0
- time_decay: exponential, half-life = 180 days (places), 1 day after end (events)
- confirmation_boost: 1.0 + (0.1 × recent_confirmations), capped at 1.5
```

Daily scheduled job recalculates scores, marks stale records (< 0.3).

---

## New module: `confirmation/` (Micro-confirmations)

```
api/src/main/java/com/wheres/api/confirmation/
├── domain/entity/
│   ├── ConfirmationRequest.java    # Question posed to nearby users
│   └── Confirmation.java          # A single yes/no response
├── application/usecase/
│   ├── GenerateConfirmationRequestsUseCase.java  # Scheduled: stale entities near active users
│   ├── SubmitConfirmationUseCase.java            # User taps yes/no
│   └── GetNearbyConfirmationRequestsUseCase.java
└── infrastructure/
    ├── persistence/...
    └── rest/ConfirmationController.java
```

**How it surfaces to users:**
- Banner on place/event detail pages: "Is this place still open? Yes / No"
- Confirmation cards in neighborhood feed (new `ConfirmationFeedSource`)
- Non-intrusive, one-tap, no effort

---

## Minimal changes to existing entities

- `Place` / `Event`: Add nullable `dataSource` field (null = user-created, backward compatible)
- `PlaceDocument` / `EventDocument`: Add `dataSource` + `freshnessScore` to ES documents
- Frontend: Small "Auto-imported" / "Verified by N users" badge on imported entities

---

## Implementation Phases

### Phase 0: Overture Maps Import (MVP cold-start) — 2-3 weeks
1. Create `ingestion` module with `IngestedRecord` entity
2. Create system bot account for imported data ownership
3. Add `DataSource` enum to Place/Event (nullable)
4. Build `OvertureFileClient` (reads GeoParquet from public S3)
5. Build `OvertureToPlaceMapper` with category mapping
6. Build `ImportOvertureDataUseCase` with dedup
7. Import one target city (e.g., Sao Paulo)
8. **Result: Map and feed populated with real places, zero cost**

### Phase 1: Web Scraping (deep enrichment) — 3-4 weeks
1. Add `websiteUrl` field to Place entity (populated from Overture import)
2. Persist extracted results directly as `Service` / `Product` / `Event` owned by Charlotte
3. Build `JsoupWebCrawler` with crawler-commons (robots.txt respect)
4. Build `ExtractStructuredDataUseCase` (JSON-LD / OpenGraph / microdata parser — free)
5. Build `ClaudeExtractionClient` + `ExtractWithLlmUseCase` (Haiku fallback for unstructured pages)
6. Track dedupe/provenance/crawl markers in `ingested_records` (`source=SCRAPED`)
7. Build `WebCrawlScheduler` (@Scheduled, crawls N place websites/day, prioritized by follows/searches)
8. **Result: 40-50% of imported places enriched with services/menus/events automatically**

### Phase 2: Eventbrite Events — 2 weeks
1. Build `EventbriteApiClient` (WebClient, same as MapboxClient)
2. Build `EventbriteToEventMapper`
3. Build `SyncEventbriteEventsUseCase` (daily cron)
4. Add source badge to frontend
5. **Result: Events calendar with real upcoming events**

### Phase 3: Micro-Confirmations — 2-3 weeks
1. Create `confirmation` module
2. Build generation + submission use cases
3. Build `ConfirmationFeedSource` for neighborhood feed
4. Frontend: confirmation banner on detail pages + feed cards
5. **Result: Users validate data with one tap, freshness improves**

### Phase 4: In-App Tip Reporting — 1-2 weeks
1. Build `ProcessTipUseCase` — receives freeform text, sends to Claude for structuring
2. Add "Report a tip" button/field in the app (builds on existing Post infrastructure)
3. LLM extracts: entity type (place/event/service), name, address, details
4. Creates real entity (or `IngestedRecord` fallback) with source=TIP and Charlotte ownership
5. **Result: Users can report "Padaria nova na Rua X, pao otimo" and it becomes structured data**

### Phase 5: Google Places Enrichment — 1-2 weeks
1. Build `GooglePlacesApiClient`
2. Build `EnrichPlaceFromGoogleUseCase` (on-demand for popular places)
3. Budget cap: prioritize places with most utility signals (contact taps, follows)
4. **Result: Important places get high-quality photos, hours, phone**

### Phase 6: Freshness Engine — 1 week
1. Build `RecalculateFreshnessUseCase` (daily scheduled)
2. Auto-hide very stale entities
3. Freshness indicators in frontend ("Last verified 2 weeks ago")
4. **Result: Self-healing data that improves over time**

---

## Critical files to modify/reference

- [CreatePlaceUseCase.java](api/src/main/java/com/wheres/api/place/application/usecase/CreatePlaceUseCase.java) — pattern for ingestion pipeline
- [PlaceEventListener.java](api/src/main/java/com/wheres/api/placeDocument/application/listener/PlaceEventListener.java) — auto-indexes imported places
- [FindOrCreateAddressUseCase.java](api/src/main/java/com/wheres/api/address/application/usecase/FindOrCreateAddressUseCase.java) — reuse for imported address resolution
- [MapboxClient.java](api/src/main/java/com/wheres/api/geocoding/infrastructure/gateway/MapboxClient.java) — pattern for external API clients
- [ExpireNeighborhoodAlertsUseCase.java](api/src/main/java/com/wheres/api/neighborhoodAlert/application/usecase/ExpireNeighborhoodAlertsUseCase.java) — pattern for @Scheduled jobs
- [AliasGenerator](api/src/main/java/com/wheres/api/alias/) — reuse for generating aliases for imported entities

## Verification

1. **Phase 0**: After Overture import, open `/map` for target city — real places should appear with correct categories and locations. Search for a known business — it should be found.
2. **Phase 1**: After web crawl, view imported places — real `Service` / `Product` / `Event` entities should exist and appear in their respective surfaces.
3. **Phase 2**: After Eventbrite sync, open `/events` — upcoming real events should appear. Click one — detail page shows correct date/venue.
4. **Phase 3**: After confirmations, view a stale imported place — confirmation banner appears. Tap "Yes" — freshness score increases. Check neighborhood feed — confirmation cards appear.
5. **Phase 5**: After Google enrichment, view a popular imported place — it should have photos, phone number, and updated hours.
6. **End-to-end**: A new user in a new city opens the app for the first time — they see a populated map, real places, upcoming events, and can interact immediately without anyone having manually created content.
