package com.wheres.api.search.infrastructure.gateway;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.search.domain.entity.SearchPlaceResult;
import com.wheres.api.search.domain.entity.SearchPlacesResults;
import com.wheres.api.search.domain.entity.SearchResult;
import com.wheres.api.search.domain.entity.SearchResults;
import com.wheres.api.search.domain.gateway.SearchGateway;
import com.wheres.api.search.domain.provider.SearchProvider;
import com.wheres.api.search.infrastructure.provider.SearchProviderRegistry;
import com.wheres.api.shared.util.ElasticsearchUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

@Component
public class ElasticsearchSearchGateway implements SearchGateway {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchSearchGateway.class);
    private static final int PAGE_SIZE = 15;
    private static final List<String> DEFAULT_INDICES = List.of("persons", "places", "events", "products", "services", "announcements");

    // Maps entity type (singular form) to Elasticsearch index name
    private static final Map<String, String> TYPE_TO_INDEX = Map.ofEntries(
            Map.entry("place", "places"),
            Map.entry("event", "events"),
            Map.entry("person", "persons"),
            Map.entry("product", "products"),
            Map.entry("service", "services"),
            Map.entry("announcement", "announcements")
    );

    private final ElasticsearchClient elasticsearchClient;
    private final SearchProviderRegistry providerRegistry;
    private final PlaceRepository placeRepository;

    public ElasticsearchSearchGateway(ElasticsearchClient elasticsearchClient,
                                       SearchProviderRegistry providerRegistry,
                                       PlaceRepository placeRepository) {
        this.elasticsearchClient = elasticsearchClient;
        this.providerRegistry = providerRegistry;
        this.placeRepository = placeRepository;
    }

    @Override
    public SearchResults search(String query, int page, String type, Boolean isOpen,
                                 Integer minRating, String priceRange,
                                 Boolean isCommercial, Boolean isNature, Boolean isPublicSpace,
                                 String eventType, String timeFilter,
                                 String condition, Double minPrice, Double maxPrice, String currency,
                                 String serviceMode,
                                 String announcementType,
                                 BigDecimal lat, BigDecimal lon, Double radiusKm) throws IOException {
        // Determine which indices to search
        List<String> indicesToSearch = resolveIndices(type);

        boolean isEmptyQuery = query == null || query.trim().isEmpty();
        boolean hasGeoFilter = lat != null && lon != null;

        // When geo filtering, request a larger buffer to compensate for post-filter reduction
        int fetchSize = hasGeoFilter ? PAGE_SIZE * 5 : PAGE_SIZE;
        int fetchFrom = hasGeoFilter ? 0 : page * PAGE_SIZE;

        SearchResponse<Map> response;
        if (isEmptyQuery) {
            response = elasticsearchClient.search(s -> s
                            .index(indicesToSearch)
                            .query(q -> q.matchAll(m -> m))
                            .from(fetchFrom)
                            .size(fetchSize),
                    Map.class
            );
        } else {
            Supplier<Query> querySupplier = buildQuerySupplier(query, "name", "description");
            response = elasticsearchClient.search(s -> s
                            .index(indicesToSearch)
                            .query(querySupplier.get())
                            .from(fetchFrom)
                            .size(fetchSize),
                    Map.class
            );
        }

        // Apply geo-proximity pre-filter on raw hits before mapping
        var hits = response.hits().hits();
        if (hasGeoFilter) {
            double latD = lat.doubleValue();
            double lonD = lon.doubleValue();
            double radius = radiusKm != null ? radiusKm : 25.0;
            hits = hits.stream()
                    .filter(hit -> {
                        Map<String, Object> source = hit.source();
                        if (source == null) return false;
                        Double hitLat = source.get("latitude") instanceof Number n ? n.doubleValue() : null;
                        Double hitLon = source.get("longitude") instanceof Number n ? n.doubleValue() : null;
                        if (hitLat == null || hitLon == null) return false;
                        return haversineKm(latD, lonD, hitLat, hitLon) <= radius;
                    })
                    .toList();
        }

        long totalHits = hasGeoFilter ? hits.size() : (response.hits().total() != null ? response.hits().total().value() : 0);

        List<SearchResult> results = hits.stream()
                .map(hit -> {
                    return providerRegistry.getProviderForIndex(hit.index())
                            .map(provider -> mapToCommonResult(provider, hit))
                            .orElseGet(() -> {
                                log.warn("No SearchProvider found for index: {}", hit.index());
                                return null;
                            });
                })
                .filter(Objects::nonNull)
                .toList();

        // Apply place-specific filters
        boolean hasPlaceFilters = isOpen != null || minRating != null || priceRange != null
                || isCommercial != null || isNature != null || isPublicSpace != null;
        if (hasPlaceFilters) {
            int beforeCount = results.size();
            results = results.stream()
                    .filter(result -> filterByPlaceCriteria(result, isOpen, minRating, priceRange,
                            isCommercial, isNature, isPublicSpace))
                    .toList();
            log.debug("Filtered results: {} -> {} (removed {})", beforeCount, results.size(), beforeCount - results.size());
            totalHits = results.size();
        }

        // Apply event-specific filters
        boolean hasEventFilters = (eventType != null && !eventType.isEmpty())
                || (timeFilter != null && !timeFilter.isEmpty());
        if (hasEventFilters) {
            int beforeCount = results.size();
            results = results.stream()
                    .filter(result -> filterByEventCriteria(result, eventType, timeFilter))
                    .toList();
            log.debug("Event filtered results: {} -> {} (removed {})", beforeCount, results.size(), beforeCount - results.size());
            totalHits = results.size();
        }

        // Apply product-specific filters (condition is product-only; price applies when type=product)
        String normalizedType = (type != null && !type.trim().isEmpty()) ? normalizeType(type.toLowerCase().trim()) : null;
        boolean isProductOnly = "product".equals(normalizedType);
        boolean isServiceOnly = "service".equals(normalizedType);

        boolean hasProductFilters = (condition != null && !condition.isEmpty())
                || (isProductOnly && (minPrice != null || maxPrice != null));
        if (hasProductFilters) {
            int beforeCount = results.size();
            results = results.stream()
                    .filter(result -> filterByProductCriteria(result, condition, minPrice, maxPrice, currency))
                    .toList();
            log.debug("Product filtered results: {} -> {} (removed {})", beforeCount, results.size(), beforeCount - results.size());
            totalHits = results.size();
        }

        // Apply service-specific filters (serviceMode is service-only; price applies when type=service)
        boolean hasServiceFilters = (serviceMode != null && !serviceMode.isEmpty())
                || (isServiceOnly && (minPrice != null || maxPrice != null));
        if (hasServiceFilters) {
            int beforeCount = results.size();
            results = results.stream()
                    .filter(result -> filterByServiceCriteria(result, serviceMode, minPrice, maxPrice, currency))
                    .toList();
            log.debug("Service filtered results: {} -> {} (removed {})", beforeCount, results.size(), beforeCount - results.size());
            totalHits = results.size();
        }

        // Apply announcement-specific filters (announcementType)
        boolean hasAnnouncementFilters = (announcementType != null && !announcementType.isEmpty());
        if (hasAnnouncementFilters) {
            int beforeCount = results.size();
            results = results.stream()
                    .filter(result -> filterByAnnouncementCriteria(result, announcementType))
                    .toList();
            log.debug("Announcement filtered results: {} -> {} (removed {})", beforeCount, results.size(), beforeCount - results.size());
            totalHits = results.size();
        }

        // Apply geo pagination after all filters
        if (hasGeoFilter) {
            int startIndex = page * PAGE_SIZE;
            int endIndex = Math.min(startIndex + PAGE_SIZE, results.size());
            totalHits = results.size();
            results = startIndex < results.size() ? results.subList(startIndex, endIndex) : List.of();
        }

        return new SearchResults(results, totalHits);
    }

    private boolean filterByProductCriteria(SearchResult result, String condition, Double minPrice, Double maxPrice, String currency) {
        if (!"products".equals(result.type())) return false;

        if (condition != null && !condition.isEmpty()) {
            if (result.condition() == null || !result.condition().equalsIgnoreCase(condition)) return false;
        }

        if (minPrice != null || maxPrice != null) {
            if (currency != null && !currency.isEmpty() && result.currency() != null
                    && !result.currency().equalsIgnoreCase(currency)) return false;
            if (result.price() == null) return false;
            if (minPrice != null && result.price() < minPrice) return false;
            if (maxPrice != null && result.price() > maxPrice) return false;
        }

        return true;
    }

    private boolean filterByServiceCriteria(SearchResult result, String serviceMode, Double minPrice, Double maxPrice, String currency) {
        if (!"services".equals(result.type())) return false;

        if (serviceMode != null && !serviceMode.isEmpty()) {
            if (result.serviceMode() == null || !result.serviceMode().equalsIgnoreCase(serviceMode)) return false;
        }

        if (minPrice != null || maxPrice != null) {
            if (currency != null && !currency.isEmpty() && result.currency() != null
                    && !result.currency().equalsIgnoreCase(currency)) return false;
            if (result.price() == null) return false;
            if (minPrice != null && result.price() < minPrice) return false;
            if (maxPrice != null && result.price() > maxPrice) return false;
        }

        return true;
    }

    private boolean filterByAnnouncementCriteria(SearchResult result, String announcementType) {
        if (!"announcements".equals(result.type())) return false;
        if (announcementType != null && !announcementType.isEmpty()) {
            if (result.announcementType() == null || !result.announcementType().equalsIgnoreCase(announcementType)) return false;
        }
        return true;
    }

    private boolean filterByEventCriteria(SearchResult result, String eventType, String timeFilter) {
        boolean isEvent = "events".equals(result.type());
        if (!isEvent) return false;

        // Filter by event type (ONLINE, PRESENTIAL, HYBRID)
        if (eventType != null && !eventType.isEmpty()) {
            if (result.eventType() == null || !result.eventType().equalsIgnoreCase(eventType)) {
                return false;
            }
        }

        // Filter by time (upcoming = starts in the future, past = already started)
        if (timeFilter != null && !timeFilter.isEmpty() && result.startDate() != null) {
            try {
                LocalDateTime startDate = LocalDateTime.parse(result.startDate(), DateTimeFormatter.ISO_DATE_TIME);
                LocalDateTime now = LocalDateTime.now();
                if ("upcoming".equals(timeFilter) && !startDate.isAfter(now)) return false;
                if ("past".equals(timeFilter) && startDate.isAfter(now)) return false;
            } catch (Exception e) {
                log.debug("Could not parse startDate '{}' for time filter", result.startDate());
            }
        }

        return true;
    }

    private boolean filterByPlaceCriteria(SearchResult result, Boolean isOpen, Integer minRating, String priceRange,
                                           Boolean isCommercial, Boolean isNature, Boolean isPublicSpace) {
        boolean isPlace = "places".equals(result.type());

        if (!isPlace) {
            return false;
        }

        if (isOpen != null && result.isOpen() != null && !result.isOpen().equals(isOpen)) {
            return false;
        }

        if (minRating != null) {
            if (result.rating() == null || result.rating() < minRating) {
                return false;
            }
        }

        if (priceRange != null && !priceRange.isEmpty()) {
            if (result.priceRange() == null || !result.priceRange().equalsIgnoreCase(priceRange)) {
                return false;
            }
        }

        if (isCommercial != null && !isCommercial.equals(result.isCommercial())) {
            return false;
        }

        if (isNature != null && !isNature.equals(result.isNature())) {
            return false;
        }

        if (isPublicSpace != null && !isPublicSpace.equals(result.isPublicSpace())) {
            return false;
        }

        return true;
    }

    private List<String> resolveIndices(String type) {
        if (type == null || type.trim().isEmpty()) {
            return DEFAULT_INDICES;
        }

        String normalizedType = normalizeType(type.toLowerCase().trim());
        String indexName = TYPE_TO_INDEX.get(normalizedType);
        if (indexName != null) {
            return List.of(indexName);
        }

        log.warn("Unknown entity type '{}', searching all indices", type);
        return DEFAULT_INDICES;
    }

    private String normalizeType(String type) {
        return switch (type) {
            case "places" -> "place";
            case "events" -> "event";
            case "persons" -> "person";
            case "products" -> "product";
            case "services" -> "service";
            case "announcements" -> "announcement";
            default -> type;
        };
    }

    @Override
    public SearchPlacesResults searchPlaces(String query, int page) throws IOException {
        if (isInvalidQuery(query)) {
            return new SearchPlacesResults(List.of(), 0);
        }

        Supplier<Query> querySupplier = buildQuerySupplier(query, "name", "description", "address", "category");
        String placesIndex = "places";

        SearchResponse<Map> response = elasticsearchClient.search(s -> s
                        .index(placesIndex)
                        .query(querySupplier.get())
                        .from(page * PAGE_SIZE)
                        .size(PAGE_SIZE),
                Map.class
        );
        long totalHits = response.hits().total() != null ? response.hits().total().value() : 0;

        SearchProvider<?> placeProvider = providerRegistry
                .getProviderForIndex(placesIndex)
                .orElseThrow(() -> new IllegalStateException("PlaceSearchProvider not registered."));

        var results = response.hits().hits().stream()
                .map(hit -> {
                    Object specific = placeProvider.mapToSearchResult(hit.source());
                    if (specific instanceof SearchPlaceResult spr) {
                        return spr;
                    } else {
                        log.warn("Provider for index {} returned unexpected type: {}", placesIndex, specific == null ? "null" : specific.getClass().getName());
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();

        return new SearchPlacesResults(results, totalHits);
    }

    private SearchResult mapToCommonResult(SearchProvider<?> provider, Hit<Map> hit) {
        Object specificResult = provider.mapToSearchResult(hit.source());
        String type = hit.index();

        if (specificResult instanceof SearchResult sr) {
            if ("services".equals(type)) {
                return SearchResult.forService(type, sr.aliasName(), sr.photoUrl(), sr.name(),
                        sr.description(), sr.address(), sr.price(), sr.currency(), sr.priceUnit(), sr.serviceStatus(), sr.serviceMode(), sr.rating());
            }
            if ("products".equals(type)) {
                return SearchResult.forProduct(type, sr.aliasName(), sr.photoUrl(), sr.name(),
                        sr.description(), sr.address(), sr.price(), sr.currency(), sr.condition(), sr.productStatus(),
                        sr.productCategory(), sr.productType(), sr.productPriceUnit(),
                        sr.bedrooms(), sr.areaM2(), sr.vehicleYear(), sr.mileageKm(),
                        sr.bathrooms(), sr.petFriendly(), sr.furnished(), sr.parkingSpots());
            }
            if ("announcements".equals(type)) {
                return SearchResult.forAnnouncement(type, sr.aliasName(), sr.photoUrl(), sr.name(),
                        sr.description(), sr.address(), sr.announcementType(), sr.announcementStatus(),
                        sr.announcementExpiresAt(), sr.announcementCreatedAt());
            }
            if (sr.startDate() != null || sr.placeName() != null || sr.isHappening() != null) {
                return SearchResult.forEvent(type, sr.aliasName(), sr.photoUrl(), sr.name(),
                        sr.description(), sr.startDate(), sr.eventType(), sr.placeName(), sr.isHappening(), sr.followerCount());
            }
            if (sr.followerCount() != null || sr.followingCount() != null || "persons".equals(type)) {
                return SearchResult.forPerson(type, sr.aliasName(), sr.photoUrl(), sr.name(),
                        sr.description(), sr.followerCount(), sr.followingCount());
            }
            return new SearchResult(type, sr.aliasName(), sr.photoUrl(), sr.name(), sr.description());
        }

        if (specificResult instanceof SearchPlaceResult spr) {
            Boolean isOpen = calculateIsOpen(spr.aliasName());

            return SearchResult.forPlace(type, spr.aliasName(), spr.photoUrl(), spr.name(),
                                         spr.description(), spr.category(), spr.address(), isOpen,
                                         spr.rating(), spr.priceRange(), spr.followerCount(),
                                         spr.isCommercial(), spr.isNature(), spr.isPublicSpace(),
                                         spr.isMobile(), spr.isResidence());
        }

        log.warn("Could not convert type {} to SearchResult.", specificResult.getClass().getName());
        return null;
    }

    private Boolean calculateIsOpen(String aliasName) {
        if (aliasName == null) return null;

        try {
            return placeRepository.findByAliasName(aliasName)
                    .map(place -> place.isOpen())
                    .orElse(null);
        } catch (Exception e) {
            log.warn("Failed to calculate isOpen for place {}: {}", aliasName, e.getMessage());
            return null;
        }
    }

    private String buildPlaceDescription(String category, String address) {
        if (category != null && address != null) {
            return String.format("%s · %s", category, address);
        } else if (category != null) {
            return category;
        } else if (address != null) {
            return address;
        }
        return null;
    }

    private Supplier<Query> buildQuerySupplier(String query, String... fields) {
        if (fields == null || fields.length == 0) {
            fields = new String[]{"name", "description"};
        }
        if (query.startsWith("&")) {
            return ElasticsearchUtil.buildOptimizedMatchQuery(query.substring(1), "aliasName");
        } else {
            return ElasticsearchUtil.buildOptimizedMultiMatchQuery(query, fields);
        }
    }

    private boolean isInvalidQuery(String query) {
        return query == null || query.trim().isEmpty();
    }

    /**
     * Haversine formula — returns distance in km between two lat/lon pairs.
     */
    private static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 6371 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
