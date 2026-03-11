package com.wheres.api.search.infrastructure.gateway;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.FunctionScore;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.search.domain.entity.SearchEventResult;
import com.wheres.api.search.domain.entity.SearchEventsResults;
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
import java.util.Set;
import java.util.function.Supplier;

@Component
public class ElasticsearchSearchGateway implements SearchGateway {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchSearchGateway.class);
    private static final int PAGE_SIZE = 15;
    private static final List<String> DEFAULT_INDICES = List.of("persons", "places", "events", "products", "services", "announcements", "service_providers");
    private static final Set<String> LOCATION_REQUIRED_TYPES = Set.of(
            "place", "event", "person", "product", "service", "announcement", "service_provider"
    );

    // Maps entity type (singular form) to Elasticsearch index name
    private static final Map<String, String> TYPE_TO_INDEX = Map.ofEntries(
            Map.entry("place", "places"),
            Map.entry("event", "events"),
            Map.entry("person", "persons"),
            Map.entry("product", "products"),
            Map.entry("service", "services"),
            Map.entry("announcement", "announcements"),
            Map.entry("service_provider", "service_providers")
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
                                 BigDecimal lat, BigDecimal lon, Double radiusKm,
                                 String category, String sortBy) throws IOException {
        // Determine which indices to search
        List<String> indicesToSearch = resolveIndices(type);
        String normalizedRequestedType = normalizeRequestedType(type);

        if (normalizedRequestedType != null
                && LOCATION_REQUIRED_TYPES.contains(normalizedRequestedType)
                && (lat == null || lon == null)) {
            log.debug("Search aborted for type '{}' because lat/lon is missing.", normalizedRequestedType);
            return new SearchResults(List.of(), 0, false);
        }

        boolean isEmptyQuery = query == null || query.trim().isEmpty();
        boolean hasGeoFilter = lat != null && lon != null;
        boolean isGeneralSearch = normalizedRequestedType == null;
        boolean useGeoBoost = hasGeoFilter && isGeneralSearch;
        boolean useGeoHardFilter = hasGeoFilter && !isGeneralSearch;

        // When hard-filtering by geo, request a larger buffer to compensate for post-filter reduction
        int fetchSize = useGeoHardFilter ? PAGE_SIZE * 5 : PAGE_SIZE;
        int fetchFrom = useGeoHardFilter ? 0 : page * PAGE_SIZE;

        // Build the base query
        Query baseQuery;
        if (isEmptyQuery) {
            baseQuery = Query.of(q -> q.matchAll(m -> m));
        } else {
            baseQuery = buildQuerySupplier(query, "name", "description").get();
        }

        SearchResponse<Map> response;
        if (useGeoBoost) {
            // General search with geo: use function_score with script_score to boost nearby results.
            double latD = lat.doubleValue();
            double lonD = lon.doubleValue();
            double scaleKm = radiusKm != null ? radiusKm : 25.0;

            String decayScript =
                    "if (!doc.containsKey('location') || doc['location'].size() == 0) return 1.0; " +
                    "double dLat = Math.toRadians(doc['location'].lat - params.lat); " +
                    "double dLon = Math.toRadians(doc['location'].lon - params.lon); " +
                    "double a = Math.sin(dLat/2)*Math.sin(dLat/2) + " +
                    "Math.cos(Math.toRadians(params.lat))*Math.cos(Math.toRadians(doc['location'].lat))*" +
                    "Math.sin(dLon/2)*Math.sin(dLon/2); " +
                    "double distKm = 6371 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a)); " +
                    "return 1.0 / (1.0 + Math.pow(distKm / params.scale, 2));";

            final Query finalBaseQuery = baseQuery;
            response = elasticsearchClient.search(s -> s
                            .index(indicesToSearch)
                            .query(q -> q
                                    .functionScore(fs -> fs
                                            .query(finalBaseQuery)
                                            .functions(FunctionScore.of(f -> f
                                                    .scriptScore(ss -> ss
                                                            .script(sc -> sc
                                                                    .source(decayScript)
                                                                    .params(Map.of(
                                                                            "lat", JsonData.of(latD),
                                                                            "lon", JsonData.of(lonD),
                                                                            "scale", JsonData.of(scaleKm)
                                                                    ))
                                                            )
                                                    )
                                                    .weight(2.0)
                                            ))
                                            .boostMode(co.elastic.clients.elasticsearch._types.query_dsl.FunctionBoostMode.Multiply)
                                            .scoreMode(co.elastic.clients.elasticsearch._types.query_dsl.FunctionScoreMode.Multiply)
                                    )
                            )
                            .from(fetchFrom)
                            .size(fetchSize),
                    Map.class
            );
        } else {
            final Query finalBaseQuery = baseQuery;
            response = elasticsearchClient.search(s -> s
                            .index(indicesToSearch)
                            .query(finalBaseQuery)
                            .from(fetchFrom)
                            .size(fetchSize),
                    Map.class
            );
        }

        // Apply geo-proximity hard filter on raw hits (type-specific search only)
        var hits = response.hits().hits();

        // Determine if the top result is "featured" (score dominates 2nd result)
        // Only applies to general search (no type filter), first page, no explicit sort
        boolean featured = false;
        if (isGeneralSearch && page == 0 && (sortBy == null || sortBy.isEmpty() || "relevance".equalsIgnoreCase(sortBy))) {
            if (hits.size() >= 2) {
                Double score0 = hits.get(0).score();
                Double score1 = hits.get(1).score();
                if (score0 != null && score1 != null && score1 > 0 && score0 >= score1 * 2.0) {
                    featured = true;
                }
            }
        }

        if (useGeoHardFilter) {
            double latD = lat.doubleValue();
            double lonD = lon.doubleValue();
            double radius = radiusKm != null ? radiusKm : 25.0;
            hits = hits.stream()
                    .filter(hit -> {
                        Map<String, Object> source = hit.source();
                        if (source == null) return false;
                        Double hitLat = extractLat(source);
                        Double hitLon = extractLon(source);
                        if (hitLat == null || hitLon == null) return false;
                        return haversineKm(latD, lonD, hitLat, hitLon) <= radius;
                    })
                    .toList();
        }

        long totalHits = useGeoHardFilter ? hits.size() : (response.hits().total() != null ? response.hits().total().value() : 0);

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
        boolean isProductOnly = "product".equals(normalizedRequestedType);
        boolean isServiceOnly = "service".equals(normalizedRequestedType);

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

        // Apply product category filter
        if (category != null && !category.isEmpty()) {
            results = results.stream()
                    .filter(result -> "product".equals(result.type())
                            && result.productCategory() != null
                            && result.productCategory().equalsIgnoreCase(category))
                    .toList();
            totalHits = results.size();
        }

        // Apply sort
        if (sortBy != null && !sortBy.isEmpty()) {
            final BigDecimal sortLat = lat;
            final BigDecimal sortLon = lon;
            results = new java.util.ArrayList<>(results);
            switch (sortBy.toLowerCase()) {
                case "price_asc" -> ((java.util.ArrayList<SearchResult>) results).sort(
                        java.util.Comparator.comparing(SearchResult::price, java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())));
                case "price_desc" -> ((java.util.ArrayList<SearchResult>) results).sort(
                        java.util.Comparator.comparing(SearchResult::price, java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())));
                case "rating_desc" -> ((java.util.ArrayList<SearchResult>) results).sort(
                        java.util.Comparator.comparing(SearchResult::rating, java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())));
                case "newest" -> ((java.util.ArrayList<SearchResult>) results).sort(
                        java.util.Comparator.comparing(
                                (SearchResult r) -> r.startDate() != null ? r.startDate() : (r.announcementCreatedAt() != null ? r.announcementCreatedAt() : ""),
                                java.util.Comparator.reverseOrder()));
                // "relevance" is default — keep ES score order
                default -> { /* no-op: keep default score order */ }
            }
        }

        // Apply geo pagination after all filters (type-specific hard filter only)
        if (useGeoHardFilter) {
            int startIndex = page * PAGE_SIZE;
            int endIndex = Math.min(startIndex + PAGE_SIZE, results.size());
            totalHits = results.size();
            results = startIndex < results.size() ? results.subList(startIndex, endIndex) : List.of();
        }

        return new SearchResults(results, totalHits, featured);
    }

    private boolean filterByProductCriteria(SearchResult result, String condition, Double minPrice, Double maxPrice, String currency) {
        if (!"product".equals(result.type())) return false;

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
        if (!"service".equals(result.type())) return false;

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
        if (!"announcement".equals(result.type())) return false;
        if (announcementType != null && !announcementType.isEmpty()) {
            if (result.announcementType() == null || !result.announcementType().equalsIgnoreCase(announcementType)) return false;
        }
        return true;
    }

    private boolean filterByEventCriteria(SearchResult result, String eventType, String timeFilter) {
        boolean isEvent = "event".equals(result.type());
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
        boolean isPlace = "place".equals(result.type());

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

        String normalizedType = normalizeRequestedType(type);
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
            case "service_providers" -> "service_provider";
            default -> type;
        };
    }

    private String normalizeRequestedType(String type) {
        if (type == null || type.trim().isEmpty()) {
            return null;
        }
        return normalizeType(type.toLowerCase().trim());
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

    @Override
    public SearchEventsResults searchEvents(String query, int page) throws IOException {
        if (isInvalidQuery(query)) {
            return new SearchEventsResults(List.of(), 0);
        }

        Supplier<Query> querySupplier = buildQuerySupplier(query, "name", "description");
        String eventsIndex = "events";

        SearchResponse<Map> response = elasticsearchClient.search(s -> s
                        .index(eventsIndex)
                        .query(querySupplier.get())
                        .from(page * PAGE_SIZE)
                        .size(PAGE_SIZE),
                Map.class
        );
        long totalHits = response.hits().total() != null ? response.hits().total().value() : 0;

        var results = response.hits().hits().stream()
                .map(hit -> {
                    return providerRegistry.getProviderForIndex(eventsIndex)
                            .map(provider -> {
                                SearchResult sr = mapToCommonResult(provider, hit);
                                if (sr == null) return null;
                                return new SearchEventResult("event", sr.aliasName(), sr.photoUrl(), sr.name(), sr.description(), sr.address());
                            })
                            .orElse(null);
                })
                .filter(Objects::nonNull)
                .toList();

        return new SearchEventsResults(results, totalHits);
    }

    private static final Map<String, String> INDEX_TO_TYPE = Map.ofEntries(
            Map.entry("places", "place"),
            Map.entry("events", "event"),
            Map.entry("persons", "person"),
            Map.entry("products", "product"),
            Map.entry("services", "service"),
            Map.entry("announcements", "announcement"),
            Map.entry("service_providers", "service_provider")
    );

    private SearchResult mapToCommonResult(SearchProvider<?> provider, Hit<Map> hit) {
        Object specificResult = provider.mapToSearchResult(hit.source());
        String type = INDEX_TO_TYPE.getOrDefault(hit.index(), hit.index());

        if (specificResult instanceof SearchResult sr) {
            if ("service".equals(type)) {
                return SearchResult.forService(type, sr.slug(), sr.photoUrl(), sr.name(),
                        sr.description(), sr.address(), sr.price(), sr.currency(), sr.priceUnit(), sr.serviceStatus(), sr.serviceMode(), sr.rating());
            }
            if ("product".equals(type)) {
                return SearchResult.forProduct(type, sr.slug(), sr.photoUrl(), sr.name(),
                        sr.description(), sr.address(), sr.price(), sr.currency(), sr.condition(), sr.productStatus(),
                        sr.productCategory(), sr.productType(), sr.productPriceUnit(),
                        sr.bedrooms(), sr.areaM2(), sr.vehicleYear(), sr.mileageKm(),
                        sr.bathrooms(), sr.petFriendly(), sr.furnished(), sr.parkingSpots());
            }
            if ("announcement".equals(type)) {
                return SearchResult.forAnnouncement(type, sr.slug(), sr.photoUrl(), sr.name(),
                        sr.description(), sr.address(), sr.announcementType(), sr.announcementStatus(),
                        sr.announcementExpiresAt(), sr.announcementCreatedAt());
            }
            if (sr.startDate() != null || sr.placeName() != null || sr.isHappening() != null) {
                return SearchResult.forEvent(type, sr.aliasName(), sr.photoUrl(), sr.name(),
                        sr.description(), sr.startDate(), sr.eventType(), sr.placeName(), sr.isHappening(), sr.followerCount());
            }
            if ("service_provider".equals(type)) {
                return sr;
            }
            if (sr.followerCount() != null || sr.followingCount() != null || "person".equals(type)) {
                return SearchResult.forPerson(type, sr.aliasName(), sr.photoUrl(), sr.name(),
                        sr.description(), sr.followerCount(), sr.followingCount());
            }
            return new SearchResult(type, sr.aliasName(), sr.slug(), sr.photoUrl(), sr.name(), sr.description());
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

    private Double extractLat(Map<String, Object> source) {
        if (source == null) return null;
        Object location = source.get("location");
        if (location instanceof Map<?, ?> map) {
            Object latObj = map.get("lat");
            if (latObj instanceof Number n) return n.doubleValue();
            if (latObj instanceof String s) {
                try {
                    return Double.parseDouble(s);
                } catch (NumberFormatException ignored) {
                }
            }
        } else if (location instanceof String s) {
            String[] parts = s.split(",");
            if (parts.length == 2) {
                try {
                    return Double.parseDouble(parts[0].trim());
                } catch (NumberFormatException ignored) {
                }
            }
        }
        Object fallback = source.get("latitude");
        return fallback instanceof Number n ? n.doubleValue() : null;
    }

    private Double extractLon(Map<String, Object> source) {
        if (source == null) return null;
        Object location = source.get("location");
        if (location instanceof Map<?, ?> map) {
            Object lonObj = map.get("lon");
            if (lonObj instanceof Number n) return n.doubleValue();
            if (lonObj instanceof String s) {
                try {
                    return Double.parseDouble(s);
                } catch (NumberFormatException ignored) {
                }
            }
        } else if (location instanceof String s) {
            String[] parts = s.split(",");
            if (parts.length == 2) {
                try {
                    return Double.parseDouble(parts[1].trim());
                } catch (NumberFormatException ignored) {
                }
            }
        }
        Object fallback = source.get("longitude");
        return fallback instanceof Number n ? n.doubleValue() : null;
    }

    /**
     * Fast name-only search for autocomplete suggestions.
     * Returns up to 16 hits (for 2-per-type diversity picking by the use case).
     * Applies geo-boost if lat/lon provided.
     */
    @Override
    public SearchResults suggest(String query, BigDecimal lat, BigDecimal lon) throws IOException {
        if (isInvalidQuery(query)) {
            return new SearchResults(List.of(), 0, false);
        }

        boolean hasGeo = lat != null && lon != null;
        Supplier<Query> nameQuery = buildQuerySupplier(query, "name");

        SearchResponse<Map> response;
        if (hasGeo) {
            double latD = lat.doubleValue();
            double lonD = lon.doubleValue();
            double scaleKm = 25.0;

            String decayScript =
                    "if (!doc.containsKey('location') || doc['location'].size() == 0) return 1.0; " +
                    "double dLat = Math.toRadians(doc['location'].lat - params.lat); " +
                    "double dLon = Math.toRadians(doc['location'].lon - params.lon); " +
                    "double a = Math.sin(dLat/2)*Math.sin(dLat/2) + " +
                    "Math.cos(Math.toRadians(params.lat))*Math.cos(Math.toRadians(doc['location'].lat))*" +
                    "Math.sin(dLon/2)*Math.sin(dLon/2); " +
                    "double distKm = 6371 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a)); " +
                    "return 1.0 / (1.0 + Math.pow(distKm / params.scale, 2));";

            final Query finalQuery = nameQuery.get();
            response = elasticsearchClient.search(s -> s
                    .index(DEFAULT_INDICES)
                    .query(q -> q
                            .functionScore(fs -> fs
                                    .query(finalQuery)
                                    .functions(FunctionScore.of(f -> f
                                            .scriptScore(ss -> ss
                                                    .script(sc -> sc
                                                            .source(decayScript)
                                                            .params(Map.of(
                                                                    "lat", JsonData.of(latD),
                                                                    "lon", JsonData.of(lonD),
                                                                    "scale", JsonData.of(scaleKm)
                                                            ))))))
                                    .boostMode(co.elastic.clients.elasticsearch._types.query_dsl.FunctionBoostMode.Multiply)
                                    .scoreMode(co.elastic.clients.elasticsearch._types.query_dsl.FunctionScoreMode.Multiply)
                            )
                    )
                    .size(16),
                    Map.class);
        } else {
            final Query finalQuery = nameQuery.get();
            response = elasticsearchClient.search(s -> s
                    .index(DEFAULT_INDICES)
                    .query(finalQuery)
                    .size(16),
                    Map.class);
        }

        var results = response.hits().hits().stream()
                .map(hit -> {
                    SearchProvider<?> provider = providerRegistry.getProviderForIndex(hit.index()).orElse(null);
                    if (provider == null) return null;
                    return mapToCommonResult(provider, hit);
                })
                .filter(Objects::nonNull)
                .toList();

        return new SearchResults(results, results.size(), false);
    }
}
