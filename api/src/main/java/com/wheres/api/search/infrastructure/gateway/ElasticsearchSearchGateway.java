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
    private static final List<String> DEFAULT_INDICES = List.of("persons", "places", "events", "products", "services");

    // Maps entity type (singular form) to Elasticsearch index name
    private static final Map<String, String> TYPE_TO_INDEX = Map.of(
            "place", "places",
            "event", "events",
            "person", "persons",
            "product", "products",
            "service", "services"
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
                                 String serviceMode) throws IOException {
        // Determine which indices to search
        List<String> indicesToSearch = resolveIndices(type);

        // If query is empty, return all results from the selected indices
        boolean isEmptyQuery = query == null || query.trim().isEmpty();

        SearchResponse<Map> response;
        if (isEmptyQuery) {
            // Match all documents when no query is provided
            response = elasticsearchClient.search(s -> s
                            .index(indicesToSearch)
                            .query(q -> q.matchAll(m -> m))
                            .from(page * PAGE_SIZE)
                            .size(PAGE_SIZE),
                    Map.class
            );
        } else {
            Supplier<Query> querySupplier = buildQuerySupplier(query, "name", "description");
            response = elasticsearchClient.search(s -> s
                            .index(indicesToSearch)
                            .query(querySupplier.get())
                            .from(page * PAGE_SIZE)
                            .size(PAGE_SIZE),
                    Map.class
            );
        }

        long totalHits = response.hits().total() != null ? response.hits().total().value() : 0;

        List<SearchResult> results = response.hits().hits().stream()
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
                        sr.description(), sr.address(), sr.price(), sr.currency(), sr.condition(), sr.productStatus());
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
}
