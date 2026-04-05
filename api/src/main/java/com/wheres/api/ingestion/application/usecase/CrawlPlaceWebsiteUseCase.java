package com.wheres.api.ingestion.application.usecase;

import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.event.EventSavedEvent;
import com.wheres.api.event.domain.model.EventStatus;
import com.wheres.api.event.domain.model.EventType;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.ingestion.application.gateway.LlmExtractionGateway;
import com.wheres.api.ingestion.application.gateway.WebCrawlerGateway;
import com.wheres.api.ingestion.domain.entity.IngestedRecord;
import com.wheres.api.ingestion.domain.model.DataSource;
import com.wheres.api.ingestion.domain.model.ExtractionMethod;
import com.wheres.api.ingestion.domain.model.IngestionStatus;
import com.wheres.api.ingestion.domain.model.MetadataType;
import com.wheres.api.ingestion.domain.repository.IngestedRecordRepository;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.event.ProductSavedEvent;
import com.wheres.api.product.domain.model.PriceUnit;
import com.wheres.api.product.domain.model.ProductCategory;
import com.wheres.api.product.domain.model.ProductStatus;
import com.wheres.api.product.domain.model.ProductType;
import com.wheres.api.product.domain.repository.ProductRepository;
import com.wheres.api.service.domain.event.ServiceSavedEvent;
import com.wheres.api.service.domain.model.ServiceMode;
import com.wheres.api.service.domain.model.ServicePriceUnit;
import com.wheres.api.service.domain.model.ServiceStatus;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.shared.feature.domain.entity.ContactInfo;
import com.wheres.api.shared.feature.domain.entity.Profile;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class CrawlPlaceWebsiteUseCase {

    private static final Logger logger = LoggerFactory.getLogger(CrawlPlaceWebsiteUseCase.class);
    private static final String CHARLOTTE_EMAIL = "charlotte@wheres.app";
    private static final String PLACE_CRAWL_ENTITY_TYPE = "PLACE_CRAWL";
        private static final int MAX_NEW_ENTITIES_PER_PLACE_PER_RUN = 12;

        private static final double MIN_CONFIDENCE_SERVICE = 0.55;
        private static final double MIN_CONFIDENCE_PRODUCT = 0.60;
        private static final double MIN_CONFIDENCE_EVENT = 0.70;

        private static final double WEAK_CONFIDENCE_SERVICE = 0.65;
        private static final double WEAK_CONFIDENCE_PRODUCT = 0.70;
        private static final double WEAK_CONFIDENCE_EVENT = 0.80;

        private static final Set<String> REJECTED_TITLES = Set.of(
            "home", "menu", "contact", "about", "services", "products",
            "saiba mais", "clique aqui", "learn more", "read more"
        );

    private final WebCrawlerGateway webCrawler;
    private final ExtractStructuredDataUseCase structuredExtractor;
    private final LlmExtractionGateway llmExtractor;
    private final PlaceRepository placeRepository;
    private final AccountRepository accountRepository;
    private final ServiceRepository serviceRepository;
    private final ProductRepository productRepository;
    private final EventRepository eventRepository;
    private final IngestedRecordRepository ingestedRecordRepository;
    private final ApplicationEventPublisher eventPublisher;

    public CrawlPlaceWebsiteUseCase(
            WebCrawlerGateway webCrawler,
            ExtractStructuredDataUseCase structuredExtractor,
            LlmExtractionGateway llmExtractor,
            PlaceRepository placeRepository,
            AccountRepository accountRepository,
            ServiceRepository serviceRepository,
            ProductRepository productRepository,
            EventRepository eventRepository,
            IngestedRecordRepository ingestedRecordRepository,
            ApplicationEventPublisher eventPublisher) {
        this.webCrawler = webCrawler;
        this.structuredExtractor = structuredExtractor;
        this.llmExtractor = llmExtractor;
        this.placeRepository = placeRepository;
        this.accountRepository = accountRepository;
        this.serviceRepository = serviceRepository;
        this.productRepository = productRepository;
        this.eventRepository = eventRepository;
        this.ingestedRecordRepository = ingestedRecordRepository;
        this.eventPublisher = eventPublisher;
    }

    public record CrawlResult(int extracted, boolean usedLlm, String error) {
        static CrawlResult success(int extracted, boolean usedLlm) {
            return new CrawlResult(extracted, usedLlm, null);
        }
        static CrawlResult failure(String error) {
            return new CrawlResult(0, false, error);
        }
    }

    @Transactional
    public CrawlResult execute(UUID placeId, String websiteUrl, String placeName, String placeCategory) {
        logger.debug("Crawling website for place {}: {}", placeName, websiteUrl);

        var place = placeRepository.findById(placeId)
                .orElse(null);
        if (place == null) {
            return CrawlResult.failure("Place not found");
        }

        var charlotte = accountRepository.findByUsername(CHARLOTTE_EMAIL)
                .orElseThrow(() -> new IllegalStateException("System account 'charlotte' not found."));
        Alias ownerAlias = charlotte.getPerson() != null ? charlotte.getPerson().getAlias() : null;
        if (ownerAlias == null) {
            return CrawlResult.failure("Charlotte alias not found");
        }

        // 1. Fetch HTML
        var fetchResult = webCrawler.fetch(websiteUrl);
        if (fetchResult.isEmpty()) {
            return CrawlResult.failure("Failed to fetch or blocked by robots.txt");
        }

        String html = fetchResult.get().html();
        String finalUrl = fetchResult.get().finalUrl();

        // 3. Try structured extraction first (free)
        List<ExtractStructuredDataUseCase.ExtractedMetadata> structured = structuredExtractor.execute(html, finalUrl);

        // Filter out low-value description-only results for LLM decision
        List<ExtractStructuredDataUseCase.ExtractedMetadata> highValue = structured.stream()
                .filter(m -> m.type() != MetadataType.DESCRIPTION)
                .toList();

        int extractedCount = 0;
        Set<String> runDedupeKeys = new HashSet<>();

        // 4. Persist structured data as real entities
        for (var meta : structured) {
            if (saveAsDomainEntity(placeId, placeName, placeCategory, finalUrl, meta.type(), meta.method(),
                    meta.title(), meta.description(), meta.rawJson(), meta.confidence(),
                    charlotte.getId(), ownerAlias, place, extractedCount, runDedupeKeys)) {
                extractedCount++;
            }
        }

        // 5. If structured extraction didn't find services/products/events, try LLM
        boolean usedLlm = false;
        if (highValue.isEmpty()) {
            Document doc = Jsoup.parse(html, finalUrl);
            String cleanText = doc.body() != null ? doc.body().text() : "";

            if (cleanText.length() > 100) {
                List<LlmExtractionGateway.ExtractedItem> llmItems =
                        llmExtractor.extractFromText(cleanText, placeName, placeCategory);

                for (var item : llmItems) {
                    MetadataType type = parseMetadataType(item.type());
                    if (saveAsDomainEntity(placeId, placeName, placeCategory, finalUrl, type, ExtractionMethod.LLM,
                            item.title(), item.description(), item.rawJson(), 0.7,
                            charlotte.getId(), ownerAlias, place, extractedCount, runDedupeKeys)) {
                        extractedCount++;
                    }
                }
                usedLlm = !llmItems.isEmpty();
            }
        }

        markPlaceCrawled(placeId);

        logger.debug("Crawled {}: {} entities extracted (LLM: {})", placeName, extractedCount, usedLlm);
        return CrawlResult.success(extractedCount, usedLlm);
    }

    private boolean saveAsDomainEntity(UUID placeId,
                                       String placeName,
                                       String placeCategory,
                                       String sourceUrl,
                                       MetadataType type,
                                       ExtractionMethod method,
                                       String title,
                                       String description,
                                       String rawJson,
                                       double confidence,
                                       UUID ownerAccountId,
                                       Alias ownerAlias,
                                       com.wheres.api.place.domain.entity.Place place,
                                       int extractedCount,
                                       Set<String> runDedupeKeys) {

        QualityGateDecision decision = evaluateQualityGate(
                placeId, sourceUrl, type, title, description, confidence, extractedCount, runDedupeKeys);

        if (!decision.accepted()) {
            auditRejection(placeId, sourceUrl, type, title, description, confidence, rawJson,
                    decision.reason(), decision.status());
            return false;
        }

        title = sanitizeTitle(title);
        description = sanitizeDescription(description);

        String dedupeKey = buildExternalId(placeId, sourceUrl, type, title, description);
        if (ingestedRecordRepository.existsBySourceAndExternalId(DataSource.SCRAPED, dedupeKey)) {
            auditRejection(placeId, sourceUrl, type, title, description, confidence, rawJson,
                    "duplicate_exact", IngestionStatus.DUPLICATE);
            return false;
        }
        runDedupeKeys.add(buildRunDedupeKey(type, title));

        switch (type) {
            case SERVICE, DESCRIPTION, OPERATING_HOURS, SOCIAL_LINK -> {
                com.wheres.api.service.domain.entity.Service service = new com.wheres.api.service.domain.entity.Service(
                        UUID.randomUUID(),
                        generateSlug(title, "service"),
                        ownerAccountId,
                        ownerAlias,
                        title,
                        description,
                        buildAdditionalInfo(type, method, sourceUrl, placeName, placeCategory),
                        null,
                        "USD",
                        ServicePriceUnit.HOURLY,
                        confidence < WEAK_CONFIDENCE_SERVICE ? ServiceStatus.PAUSED : ServiceStatus.ACTIVE,
                        ServiceMode.ON_SITE,
                        place,
                        null,
                        new ContactInfo(),
                        false,
                        true,
                        List.of(),
                        null,
                        null,
                        null,
                        false,
                        null,
                        null,
                        null,
                        null,
                        null
                );
                var saved = serviceRepository.save(service);
                eventPublisher.publishEvent(new ServiceSavedEvent(saved));
                saveIngestedRecord(dedupeKey, "SERVICE", saved.getId(), confidence, rawJson);
                return true;
            }
            case PRODUCT, MENU_ITEM -> {
                Product product = Product.builder()
                    .id(UUID.randomUUID())
                    .slug(generateSlug(title, "product"))
                    .ownerAccountId(ownerAccountId)
                    .ownerAlias(ownerAlias)
                    .title(title)
                    .description(description)
                    .additionalInfo(buildAdditionalInfo(type, method, sourceUrl, placeName, placeCategory))
                    .currency("USD")
                    .productType(ProductType.SALE)
                    .priceUnit(PriceUnit.TOTAL)
                    .category(ProductCategory.GENERAL)
                    .status(confidence < WEAK_CONFIDENCE_PRODUCT ? ProductStatus.PAUSED : ProductStatus.ACTIVE)
                    .place(place)
                    .contactInfo(new ContactInfo())
                    .showSeller(false)
                    .listedOnProfile(true)
                    .photoUrls(List.of())
                    .viewCount(0L)
                    .negotiable(false)
                    .build();
                var saved = productRepository.save(product);
                eventPublisher.publishEvent(new ProductSavedEvent(saved));
                saveIngestedRecord(dedupeKey, "PRODUCT", saved.getId(), confidence, rawJson);
                return true;
            }
            case EVENT -> {
                Event event = Event.builder()
                        .profile(Profile.builder()
                                .name(title)
                                .description(description)
                                .build())
                        .alias(com.wheres.api.alias.domain.entity.Alias.builder()
                                .aliasName(generateSlug(title, "event"))
                                .aliasType(com.wheres.api.alias.domain.model.AliasType.EVENT)
                                .build())
                        .ownerAlias(ownerAlias)
                        .ownerAccountId(ownerAccountId)
                        .startDate(LocalDateTime.now().plusDays(7))
                        .endDate(LocalDateTime.now().plusDays(7).plusHours(2))
                        .eventType(EventType.PRESENTIAL)
                        .status(confidence < WEAK_CONFIDENCE_EVENT ? EventStatus.DRAFT : EventStatus.PUBLISHED)
                        .place(place)
                        .externalUrl(sourceUrl)
                        .build();
                var saved = eventRepository.save(event);
                eventPublisher.publishEvent(new EventSavedEvent(saved));
                saveIngestedRecord(dedupeKey, "EVENT", saved.getId(), confidence, rawJson);
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    private void saveIngestedRecord(String externalId,
                                    String entityType,
                                    UUID entityId,
                                    double confidence,
                                    String rawJson) {
        IngestedRecord record = IngestedRecord.builder()
                .source(DataSource.SCRAPED)
                .externalId(externalId)
                .entityType(entityType)
                .entityId(entityId)
                .status(IngestionStatus.INDEXED)
                .confidenceScore(confidence)
                .ingestedAt(Instant.now())
                .rawDataHash(hashRawData(rawJson != null ? rawJson : externalId))
                .build();
        ingestedRecordRepository.save(record);
    }

    private void auditRejection(UUID placeId,
                                String sourceUrl,
                                MetadataType type,
                                String title,
                                String description,
                                double confidence,
                                String rawJson,
                                String reason,
                                IngestionStatus status) {
        String fingerprint = placeId + "|" + sourceUrl + "|" + type + "|" + title + "|" + reason;
        String rejectionExternalId = "rejected:reason=" + reason + ":" + hashRawData(fingerprint);

        if (ingestedRecordRepository.existsBySourceAndExternalId(DataSource.SCRAPED, rejectionExternalId)) {
            return;
        }

        IngestedRecord rejected = IngestedRecord.builder()
                .source(DataSource.SCRAPED)
                .externalId(rejectionExternalId)
                .entityType("REJECTED_" + type.name())
                .entityId(null)
                .status(status)
                .confidenceScore(confidence)
                .ingestedAt(Instant.now())
                .rawDataHash(hashRawData(
                        (rawJson != null ? rawJson : "") + "|reason=" + reason + "|desc=" + (description != null ? description : "")))
                .build();
        ingestedRecordRepository.save(rejected);
    }

    private void markPlaceCrawled(UUID placeId) {
        String externalId = "place-crawl:" + placeId;
        if (ingestedRecordRepository.existsBySourceAndExternalId(DataSource.SCRAPED, externalId)) {
            return;
        }

        IngestedRecord marker = IngestedRecord.builder()
                .source(DataSource.SCRAPED)
                .externalId(externalId)
                .entityType(PLACE_CRAWL_ENTITY_TYPE)
                .entityId(placeId)
                .status(IngestionStatus.INDEXED)
                .confidenceScore(1.0)
                .ingestedAt(Instant.now())
                .rawDataHash(hashRawData(placeId.toString()))
                .build();
        ingestedRecordRepository.save(marker);
    }

    private String buildExternalId(UUID placeId,
                                   String sourceUrl,
                                   MetadataType type,
                                   String title,
                                   String description) {
        String fingerprint = placeId + "|" + sourceUrl + "|" + type + "|" + title + "|" + (description != null ? description : "");
        return "scraped:" + hashRawData(fingerprint);
    }

    private QualityGateDecision evaluateQualityGate(UUID placeId,
                                                    String sourceUrl,
                                                    MetadataType type,
                                                    String title,
                                                    String description,
                                                    double confidence,
                                                    int extractedCount,
                                                    Set<String> runDedupeKeys) {
        if (extractedCount >= MAX_NEW_ENTITIES_PER_PLACE_PER_RUN) {
            return QualityGateDecision.reject("limit_per_place", IngestionStatus.FAILED);
        }

        String sanitizedTitle = sanitizeTitle(title);
        if (sanitizedTitle == null) {
            return QualityGateDecision.reject("invalid_title", IngestionStatus.FAILED);
        }

        String normalized = sanitizedTitle.toLowerCase(Locale.ROOT);
        if (REJECTED_TITLES.contains(normalized)) {
            return QualityGateDecision.reject("generic_title", IngestionStatus.FAILED);
        }

        String runDedupe = buildRunDedupeKey(type, sanitizedTitle);
        if (runDedupeKeys.contains(runDedupe)) {
            return QualityGateDecision.reject("duplicate_in_run", IngestionStatus.DUPLICATE);
        }

        if (!hasMinimumConfidence(type, confidence)) {
            return QualityGateDecision.reject("low_confidence", IngestionStatus.FAILED);
        }

        String desc = sanitizeDescription(description);
        if (desc != null && desc.length() < 8 && type == MetadataType.EVENT) {
            return QualityGateDecision.reject("event_description_too_short", IngestionStatus.FAILED);
        }

        if (sourceUrl == null || sourceUrl.isBlank()) {
            return QualityGateDecision.reject("missing_source_url", IngestionStatus.FAILED);
        }

        return QualityGateDecision.accept();
    }

    private boolean hasMinimumConfidence(MetadataType type, double confidence) {
        return switch (type) {
            case EVENT -> confidence >= MIN_CONFIDENCE_EVENT;
            case PRODUCT, MENU_ITEM -> confidence >= MIN_CONFIDENCE_PRODUCT;
            default -> confidence >= MIN_CONFIDENCE_SERVICE;
        };
    }

    private String buildRunDedupeKey(MetadataType type, String title) {
        return type.name() + "|" + normalizeForDedupe(title);
    }

    private String normalizeForDedupe(String value) {
        return value.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private String sanitizeTitle(String title) {
        if (title == null) {
            return null;
        }
        String cleaned = title.trim().replaceAll("\\s+", " ");
        if (cleaned.length() < 4) {
            return null;
        }
        if (cleaned.length() > 120) {
            cleaned = cleaned.substring(0, 120).trim();
        }
        return cleaned;
    }

    private String sanitizeDescription(String description) {
        if (description == null) {
            return null;
        }
        String cleaned = description.trim().replaceAll("\\s+", " ");
        if (cleaned.isBlank()) {
            return null;
        }
        if (cleaned.length() > 600) {
            cleaned = cleaned.substring(0, 600).trim();
        }
        return cleaned;
    }

    private record QualityGateDecision(boolean accepted, String reason, IngestionStatus status) {
        static QualityGateDecision accept() {
            return new QualityGateDecision(true, null, null);
        }

        static QualityGateDecision reject(String reason, IngestionStatus status) {
            return new QualityGateDecision(false, reason, status);
        }
    }

    private String buildAdditionalInfo(MetadataType type,
                                       ExtractionMethod method,
                                       String sourceUrl,
                                       String placeName,
                                       String placeCategory) {
        return "Source=SCRAPED; method=" + method.name() + "; metadataType=" + type.name()
                + "; placeName=" + placeName + "; placeCategory=" + placeCategory + "; url=" + sourceUrl;
    }

    private String generateSlug(String title, String prefix) {
        String base = title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
        if (base.isEmpty()) {
            base = prefix;
        }
        return base + "-" + UUID.randomUUID().toString().substring(0, 6);
    }

    private String hashRawData(String content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            return null;
        }
    }

    private MetadataType parseMetadataType(String type) {
        try {
            return MetadataType.valueOf(type.toUpperCase());
        } catch (Exception e) {
            return MetadataType.SERVICE;
        }
    }
}
