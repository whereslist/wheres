package com.wheres.api.ingestion.infrastructure.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wheres.api.ingestion.application.usecase.BatchCrawlWebsitesUseCase;
import com.wheres.api.ingestion.application.usecase.CrawlPlaceWebsiteUseCase;
import com.wheres.api.ingestion.application.usecase.ImportOvertureDataUseCase;
import com.wheres.api.ingestion.application.usecase.SyncEventbriteEventsUseCase;
import com.wheres.api.ingestion.domain.model.DataSource;
import com.wheres.api.ingestion.domain.model.IngestionStatus;
import com.wheres.api.ingestion.infrastructure.persistence.IngestedRecordEntity;
import com.wheres.api.ingestion.infrastructure.persistence.SpringDataIngestedRecordRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/ingestion")
public class IngestionController {

    private static final String PLACE_CRAWL_ENTITY_TYPE = "PLACE_CRAWL";
        private static final String REJECTED_PREFIX = "REJECTED_";

    private final ImportOvertureDataUseCase importOvertureDataUseCase;
    private final BatchCrawlWebsitesUseCase batchCrawlWebsitesUseCase;
    private final CrawlPlaceWebsiteUseCase crawlPlaceWebsiteUseCase;
    private final SyncEventbriteEventsUseCase syncEventbriteEventsUseCase;
    private final SpringDataIngestedRecordRepository ingestedRecordRepository;
        private final ObjectMapper objectMapper;

    public IngestionController(ImportOvertureDataUseCase importOvertureDataUseCase,
                               BatchCrawlWebsitesUseCase batchCrawlWebsitesUseCase,
                               CrawlPlaceWebsiteUseCase crawlPlaceWebsiteUseCase,
                               SyncEventbriteEventsUseCase syncEventbriteEventsUseCase,
                                                           SpringDataIngestedRecordRepository ingestedRecordRepository,
                                                           ObjectMapper objectMapper) {
        this.importOvertureDataUseCase = importOvertureDataUseCase;
        this.batchCrawlWebsitesUseCase = batchCrawlWebsitesUseCase;
        this.crawlPlaceWebsiteUseCase = crawlPlaceWebsiteUseCase;
        this.syncEventbriteEventsUseCase = syncEventbriteEventsUseCase;
        this.ingestedRecordRepository = ingestedRecordRepository;
                this.objectMapper = objectMapper;
    }

    // ========== Phase 0: Overture Maps ==========

    @PostMapping("/overture/import")
    public ResponseEntity<Map<String, Object>> triggerOvertureImport(
            @RequestBody OvertureImportRequest request) {

        var result = importOvertureDataUseCase.execute(
                request.filePath(),
                request.minLat(),
                request.maxLat(),
                request.minLon(),
                request.maxLon());

        return ResponseEntity.ok(Map.of(
                "imported", result.imported(),
                "skipped", result.skipped(),
                "failed", result.failed()
        ));
    }

        @GetMapping("/overture/datasets")
        public ResponseEntity<List<OvertureDatasetItem>> listOvertureDatasets() {
                Path dir = Path.of("data", "overture");
                if (!Files.exists(dir) || !Files.isDirectory(dir)) {
                        return ResponseEntity.ok(List.of());
                }

                try (var stream = Files.list(dir)) {
                        List<OvertureDatasetItem> items = stream
                                        .filter(path -> path.getFileName().toString().endsWith(".geojson"))
                                        .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                                        .map(this::toOvertureDatasetItem)
                                        .toList();
                        return ResponseEntity.ok(items);
                } catch (Exception e) {
                        return ResponseEntity.ok(List.of());
                }
        }

    // ========== Phase 1: Web Scraping ==========

    @PostMapping("/webcrawl/batch")
    public ResponseEntity<Map<String, Object>> triggerBatchCrawl(
            @RequestParam(defaultValue = "50") int batchSize) {

        var result = batchCrawlWebsitesUseCase.execute(batchSize);

        return ResponseEntity.ok(Map.of(
                "crawled", result.crawled(),
                "extracted", result.extracted(),
                "failed", result.failed(),
                "skipped", result.skipped()
        ));
    }

    @PostMapping("/webcrawl/place/{placeId}")
    public ResponseEntity<Map<String, Object>> crawlSinglePlace(
            @PathVariable UUID placeId,
            @RequestBody CrawlPlaceRequest request) {

        var result = crawlPlaceWebsiteUseCase.execute(
                placeId, request.websiteUrl(), request.placeName(), request.placeCategory());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("extracted", result.extracted());
        response.put("usedLlm", result.usedLlm());
        if (result.error() != null) {
            response.put("error", result.error());
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/webcrawl/stats")
    public ResponseEntity<Map<String, Object>> getWebCrawlStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        long totalScrapedEntities = ingestedRecordRepository.countBySource(DataSource.SCRAPED)
                - ingestedRecordRepository.countBySourceAndEntityType(DataSource.SCRAPED, PLACE_CRAWL_ENTITY_TYPE);
        long crawledPlaces = ingestedRecordRepository
                .findDistinctEntityIdsBySourceAndEntityType(DataSource.SCRAPED, PLACE_CRAWL_ENTITY_TYPE)
                .size();

        stats.put("totalMetadataItems", Math.max(totalScrapedEntities, 0));
        stats.put("placesCrawled", crawledPlaces);

        return ResponseEntity.ok(stats);
    }

    // ========== Phase 2: Eventbrite ==========

    @PostMapping("/eventbrite/sync")
    public ResponseEntity<Map<String, Object>> triggerEventbriteSync(@RequestBody EventbriteSyncRequest request) {
        var result = syncEventbriteEventsUseCase.execute(
                request.centerLat(),
                request.centerLon(),
                request.within(),
                request.pageSize(),
                request.maxPages());

        return ResponseEntity.ok(Map.of(
                "imported", result.imported(),
                "skipped", result.skipped(),
                "failed", result.failed()
        ));
    }

    // ========== Shared Stats ==========

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getIngestionStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        long totalRecords = ingestedRecordRepository.count();
        stats.put("totalRecords", totalRecords);

        Map<String, Long> bySource = Arrays.stream(DataSource.values())
                .collect(Collectors.toMap(
                        DataSource::name,
                        s -> ingestedRecordRepository.countBySource(s),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
        stats.put("bySource", bySource);

        Map<String, Long> overtureByStatus = Arrays.stream(IngestionStatus.values())
                .collect(Collectors.toMap(
                        IngestionStatus::name,
                        s -> ingestedRecordRepository.countBySourceAndStatus(DataSource.OVERTURE, s),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
        stats.put("overtureByStatus", overtureByStatus);

        long totalScrapedEntities = ingestedRecordRepository.countBySource(DataSource.SCRAPED)
                - ingestedRecordRepository.countBySourceAndEntityType(DataSource.SCRAPED, PLACE_CRAWL_ENTITY_TYPE);
        long crawledPlaces = ingestedRecordRepository
                .findDistinctEntityIdsBySourceAndEntityType(DataSource.SCRAPED, PLACE_CRAWL_ENTITY_TYPE)
                .size();
        long rejectedCount = ingestedRecordRepository
                .findBySourceAndEntityTypeStartingWith(DataSource.SCRAPED, REJECTED_PREFIX, PageRequest.of(0, 1))
                .getTotalElements();
        stats.put("totalMetadataItems", Math.max(totalScrapedEntities, 0));
        stats.put("placesCrawled", crawledPlaces);
        stats.put("rejectedByQualityGate", rejectedCount);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/records")
    public ResponseEntity<Page<IngestedRecordEntity>> listRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) DataSource source) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "ingestedAt"));

        Page<IngestedRecordEntity> records = source != null
                ? ingestedRecordRepository.findBySource(source, pageRequest)
                : ingestedRecordRepository.findAll(pageRequest);

        return ResponseEntity.ok(records);
    }

        @GetMapping("/rejections")
        public ResponseEntity<Page<IngestedRecordEntity>> listQualityGateRejections(
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "20") int size,
                        @RequestParam(required = false) String reason) {

                PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "ingestedAt"));

                Page<IngestedRecordEntity> records;
                if (reason != null && !reason.isBlank()) {
                        records = ingestedRecordRepository.findBySourceAndEntityTypeStartingWithAndExternalIdContainingIgnoreCase(
                                        DataSource.SCRAPED,
                                        REJECTED_PREFIX,
                                        "reason=" + reason,
                                        pageRequest
                        );
                } else {
                        records = ingestedRecordRepository.findBySourceAndEntityTypeStartingWith(
                                        DataSource.SCRAPED,
                                        REJECTED_PREFIX,
                                        pageRequest
                        );
                }

                return ResponseEntity.ok(records);
        }

    // ========== Request DTOs ==========

    public record OvertureImportRequest(
            String filePath,
            double minLat,
            double maxLat,
            double minLon,
            double maxLon
    ) {}

    public record CrawlPlaceRequest(
            String websiteUrl,
            String placeName,
            String placeCategory
    ) {}

    public record EventbriteSyncRequest(
            double centerLat,
            double centerLon,
            String within,
            int pageSize,
            int maxPages
    ) {}

        public record OvertureDatasetItem(
                        String fileName,
                        String filePath,
                        Double minLat,
                        Double maxLat,
                        Double minLon,
                        Double maxLon,
                        Long sizeBytes,
                        String lastRelease,
                        String lastRun
        ) {}

        private OvertureDatasetItem toOvertureDatasetItem(Path geojsonPath) {
                String fileName = geojsonPath.getFileName().toString();
                String filePath = "data/overture/" + fileName;
                Long sizeBytes = safeSize(geojsonPath);

                Path statePath = Path.of(geojsonPath.toString() + ".state");
                if (!Files.exists(statePath)) {
                        return new OvertureDatasetItem(fileName, filePath, null, null, null, null, sizeBytes, null, null);
                }

                try {
                        JsonNode root = objectMapper.readTree(statePath.toFile());
                        JsonNode bbox = root.path("bbox");

                        Double minLon = bbox.has("xmin") ? bbox.get("xmin").asDouble() : null;
                        Double minLat = bbox.has("ymin") ? bbox.get("ymin").asDouble() : null;
                        Double maxLon = bbox.has("xmax") ? bbox.get("xmax").asDouble() : null;
                        Double maxLat = bbox.has("ymax") ? bbox.get("ymax").asDouble() : null;

                        String lastRelease = root.has("last_release") ? root.get("last_release").asText() : null;
                        String lastRun = root.has("last_run") ? root.get("last_run").asText() : null;

                        return new OvertureDatasetItem(
                                        fileName,
                                        filePath,
                                        minLat,
                                        maxLat,
                                        minLon,
                                        maxLon,
                                        sizeBytes,
                                        lastRelease,
                                        lastRun
                        );
                } catch (Exception e) {
                        return new OvertureDatasetItem(fileName, filePath, null, null, null, null, sizeBytes, null, null);
                }
        }

        private Long safeSize(Path path) {
                try {
                        return Files.size(path);
                } catch (Exception e) {
                        return null;
                }
        }
}
