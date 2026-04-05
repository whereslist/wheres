package com.wheres.api.ingestion.application.usecase;

import com.wheres.api.ingestion.domain.model.DataSource;
import com.wheres.api.ingestion.infrastructure.persistence.SpringDataIngestedRecordRepository;
import com.wheres.api.place.infrastructure.persistence.PlaceEntity;
import com.wheres.api.place.infrastructure.persistence.SpringDataPlaceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BatchCrawlWebsitesUseCase {

    private static final Logger logger = LoggerFactory.getLogger(BatchCrawlWebsitesUseCase.class);
    private static final String PLACE_CRAWL_ENTITY_TYPE = "PLACE_CRAWL";

    private final SpringDataPlaceRepository placeRepository;
    private final SpringDataIngestedRecordRepository ingestedRecordRepository;
    private final CrawlPlaceWebsiteUseCase crawlPlaceWebsiteUseCase;

    public BatchCrawlWebsitesUseCase(
            SpringDataPlaceRepository placeRepository,
            SpringDataIngestedRecordRepository ingestedRecordRepository,
            CrawlPlaceWebsiteUseCase crawlPlaceWebsiteUseCase) {
        this.placeRepository = placeRepository;
        this.ingestedRecordRepository = ingestedRecordRepository;
        this.crawlPlaceWebsiteUseCase = crawlPlaceWebsiteUseCase;
    }

    public record BatchResult(int crawled, int extracted, int failed, int skipped) {}

    public BatchResult execute(int batchSize) {
        logger.info("Starting batch website crawl, batch size: {}", batchSize);

        Set<UUID> alreadyCrawledPlaceIds = ingestedRecordRepository
            .findDistinctEntityIdsBySourceAndEntityType(DataSource.SCRAPED, PLACE_CRAWL_ENTITY_TYPE)
            .stream()
            .collect(Collectors.toSet());

        List<PlaceEntity> placesToCrawl;
        if (alreadyCrawledPlaceIds.isEmpty()) {
            placesToCrawl = placeRepository.findAllWithWebsiteUrl(PageRequest.of(0, batchSize));
        } else {
            placesToCrawl = placeRepository.findWithWebsiteUrlExcluding(
                    alreadyCrawledPlaceIds, PageRequest.of(0, batchSize));
        }

        int crawled = 0, extracted = 0, failed = 0;

        for (PlaceEntity place : placesToCrawl) {
            try {
                String categoryName = place.getCategoryEntity() != null
                        ? place.getCategoryEntity().getName()
                        : "Business";
                String placeName = place.getProfile() != null
                        ? place.getProfile().getName()
                        : "Unknown";

                var result = crawlPlaceWebsiteUseCase.execute(
                        place.getId(),
                        place.getWebsiteUrl(),
                        placeName,
                        categoryName
                );

                crawled++;
                if (result.error() != null) {
                    failed++;
                } else {
                    extracted += result.extracted();
                }

            } catch (Exception e) {
                failed++;
                logger.debug("Batch crawl failed for place {}: {}", place.getId(), e.getMessage());
            }
        }

        int skipped = (int) alreadyCrawledPlaceIds.size();
        logger.info("Batch crawl complete: {} crawled, {} entities extracted, {} failed, {} already crawled",
                crawled, extracted, failed, skipped);
        return new BatchResult(crawled, extracted, failed, skipped);
    }
}
