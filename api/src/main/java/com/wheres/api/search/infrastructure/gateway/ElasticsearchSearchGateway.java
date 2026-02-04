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
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

@Component
public class ElasticsearchSearchGateway implements SearchGateway {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchSearchGateway.class);
    private static final int PAGE_SIZE = 15;
    private static final List<String> DEFAULT_INDICES = List.of("persons", "places", "events");
    
    // Maps entity type (singular form) to Elasticsearch index name
    private static final Map<String, String> TYPE_TO_INDEX = Map.of(
            "place", "places",
            "event", "events",
            "person", "persons"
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
                                 Integer minRating, String priceRange) throws IOException {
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

        // Apply place-specific filters (isOpen, minRating, priceRange)
        boolean hasPlaceFilters = isOpen != null || minRating != null || priceRange != null;
        if (hasPlaceFilters) {
            log.debug("Applying place filters - isOpen: {}, minRating: {}, priceRange: {}", isOpen, minRating, priceRange);
            int beforeCount = results.size();
            results = results.stream()
                    .filter(result -> filterByPlaceCriteria(result, isOpen, minRating, priceRange))
                    .toList();
            log.debug("Filtered results: {} -> {} (removed {})", beforeCount, results.size(), beforeCount - results.size());
            // Update totalHits to reflect filtered count
            totalHits = results.size();
        }

        return new SearchResults(results, totalHits);
    }
    
    /**
     * Filters a result by place-specific criteria. Returns true if the result should be included.
     * Non-place results (events, persons) are excluded when any place filter is active.
     */
    private boolean filterByPlaceCriteria(SearchResult result, Boolean isOpen, Integer minRating, String priceRange) {
        // Check if this is a place result by the type (index name)
        boolean isPlace = "places".equals(result.type());
        
        log.debug("Filtering result: type={}, isPlace={}, rating={}, priceRange={}", 
                  result.type(), isPlace, result.rating(), result.priceRange());
        
        // If it's not a place and we have place filters, exclude it
        if (!isPlace) {
            log.debug("Excluding non-place result");
            return false;
        }
        
        // Apply isOpen filter
        if (isOpen != null && result.isOpen() != null && !result.isOpen().equals(isOpen)) {
            log.debug("Excluding due to isOpen filter");
            return false;
        }
        
        // Apply minRating filter
        if (minRating != null) {
            if (result.rating() == null || result.rating() < minRating) {
                log.debug("Excluding due to minRating filter: result.rating={}, minRating={}", result.rating(), minRating);
                return false;
            }
        }
        
        // Apply priceRange filter
        if (priceRange != null && !priceRange.isEmpty()) {
            if (result.priceRange() == null || !result.priceRange().equalsIgnoreCase(priceRange)) {
                log.debug("Excluding due to priceRange filter: result.priceRange={}, priceRange={}", result.priceRange(), priceRange);
                return false;
            }
        }
        
        log.debug("Including result");
        return true;
    }
    
    /**
     * Resolves the indices to search based on the type parameter.
     * Accepts both singular (place) and plural (places) forms.
     * @param type Optional entity type: "place", "event", or "person"
     * @return List of Elasticsearch index names to search
     */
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
    
    /**
     * Normalizes type from plural to singular form.
     */
    private String normalizeType(String type) {
        return switch (type) {
            case "places" -> "place";
            case "events" -> "event";
            case "persons" -> "person";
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
            // If it's already a SearchResult, preserve all fields but update the type
            // This handles events which return SearchResult.forEvent() with all fields
            if (sr.startDate() != null || sr.placeName() != null || sr.isHappening() != null) {
                // It's an event - preserve event-specific fields including followerCount
                return SearchResult.forEvent(type, sr.aliasName(), sr.photoUrl(), sr.name(),
                        sr.description(), sr.startDate(), sr.placeName(), sr.isHappening(), sr.followerCount());
            }
            // Check if it's a person result - preserve person-specific fields
            if (sr.followerCount() != null || sr.followingCount() != null || "persons".equals(type)) {
                return SearchResult.forPerson(type, sr.aliasName(), sr.photoUrl(), sr.name(),
                        sr.description(), sr.followerCount(), sr.followingCount());
            }
            // Default case - return basic fields
            return new SearchResult(type, sr.aliasName(), sr.photoUrl(), sr.name(), sr.description());
        }

        if (specificResult instanceof SearchPlaceResult spr) {
            // Build a proper description, avoiding "null - null"
            String description = buildPlaceDescription(spr.category(), spr.address());

            // Calculate isOpen dynamically by looking up the place
            Boolean isOpen = calculateIsOpen(spr.aliasName());

            // Return with extended place fields including isOpen, rating, priceRange, and followerCount
            return SearchResult.forPlace(type, spr.aliasName(), spr.photoUrl(), spr.name(),
                                         description, spr.category(), spr.address(), isOpen,
                                         spr.rating(), spr.priceRange(), spr.followerCount());
        }

        log.warn("Could not convert type {} to SearchResult.", specificResult.getClass().getName());
        return null;
    }
    
    /**
     * Calculates if a place is currently open by looking up the place in the database.
     * This is calculated dynamically because it depends on the current time.
     */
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
    
    /**
     * Builds a description for a place, gracefully handling null values.
     */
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