package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.infrastructure.mapper.EventMapper;
import com.wheres.api.event.infrastructure.persistence.SpringDataEventRepository;
import com.wheres.api.favorite.domain.repository.FavoriteRepository;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.infrastructure.mapper.PlaceMapper;
import com.wheres.api.place.infrastructure.persistence.SpringDataPlaceRepository;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.infrastructure.mapper.ProductMapper;
import com.wheres.api.product.infrastructure.persistence.SpringDataProductRepository;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.infrastructure.mapper.ServiceMapper;
import com.wheres.api.service.infrastructure.persistence.SpringDataServiceRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * "Em alta" — items with the highest recent engagement (follows + favorites)
 * in a 7-day window. Sorted by combined engagement score descending.
 */
@Component
public class TrendingFeedSource implements SectionedNeighborhoodFeedSource {

    private static final int TRENDING_WINDOW_DAYS = 7;

    private final SpringDataPlaceRepository placeRepository;
    private final SpringDataEventRepository eventRepository;
    private final SpringDataProductRepository productRepository;
    private final SpringDataServiceRepository serviceRepository;
    private final PlaceMapper placeMapper;
    private final EventMapper eventMapper;
    private final ProductMapper productMapper;
    private final ServiceMapper serviceMapper;
    private final FollowRepository followRepository;
    private final FavoriteRepository favoriteRepository;
    private final AliasPhotoResolver aliasPhotoResolver;

    public TrendingFeedSource(SpringDataPlaceRepository placeRepository,
                              SpringDataEventRepository eventRepository,
                              SpringDataProductRepository productRepository,
                              SpringDataServiceRepository serviceRepository,
                              PlaceMapper placeMapper,
                              EventMapper eventMapper,
                              ProductMapper productMapper,
                              ServiceMapper serviceMapper,
                              FollowRepository followRepository,
                              FavoriteRepository favoriteRepository,
                              AliasPhotoResolver aliasPhotoResolver) {
        this.placeRepository = placeRepository;
        this.eventRepository = eventRepository;
        this.productRepository = productRepository;
        this.serviceRepository = serviceRepository;
        this.placeMapper = placeMapper;
        this.eventMapper = eventMapper;
        this.productMapper = productMapper;
        this.serviceMapper = serviceMapper;
        this.followRepository = followRepository;
        this.favoriteRepository = favoriteRepository;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    @Override
    public String getSectionKey() {
        return "trending";
    }

    @Override
    public int getOrder() {
        return 2;
    }

    @Override
    public List<FeedItem> getItems(NeighborhoodFeedContext context, int limit) {
        double lat = context.latitude().doubleValue();
        double lon = context.longitude().doubleValue();
        double radius = context.radiusKm();
        Instant since = Instant.now().minus(TRENDING_WINDOW_DAYS, ChronoUnit.DAYS);
        PageRequest page = PageRequest.of(0, limit * 2);

        // 1. Collect all domain objects
        List<Place> places = placeRepository.findNearby(lat, lon, radius, page).stream()
                .map(placeMapper::toDomain).toList();
        List<Event> events = eventRepository.findNearbyPublished(lat, lon, radius, context.maxAgeDays(), page).stream()
                .map(eventMapper::toDomain).toList();
        List<Product> products = productRepository.findNearbyActive(lat, lon, radius, context.maxAgeDays(), page).stream()
                .map(productMapper::toDomain).toList();
        List<Service> services = serviceRepository.findNearbyActive(lat, lon, radius, context.maxAgeDays(), page).stream()
                .map(serviceMapper::toDomain).toList();

        // 2. Batch photo resolve (1 query instead of N)
        Map<String, AliasType> photoKeys = new HashMap<>();
        places.forEach(p -> photoKeys.put(p.getAliasName(), AliasType.PLACE));
        events.forEach(e -> photoKeys.put(e.getAliasName(), AliasType.EVENT));
        products.forEach(p -> {
            String ownerAlias = p.getOwnerAliasName();
            if (ownerAlias != null) {
                AliasType t = p.getOwnerAlias() != null ? p.getOwnerAlias().getAliasType() : AliasType.PERSON;
                photoKeys.put(ownerAlias, t);
            }
        });
        services.forEach(s -> {
            if (s.getOwnerAlias() != null && s.getOwnerAlias().getAliasName() != null) {
                photoKeys.put(s.getOwnerAlias().getAliasName(), s.getOwnerAlias().getAliasType());
            }
        });
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);

        // 3. Batch engagement counts (8 queries instead of ~240)
        Set<UUID> placeIds = places.stream().map(Place::getId).collect(Collectors.toSet());
        Set<UUID> eventIds = events.stream().map(Event::getId).collect(Collectors.toSet());
        Set<UUID> productIds = products.stream().map(Product::getId).collect(Collectors.toSet());
        Set<UUID> serviceIds = services.stream().map(Service::getId).collect(Collectors.toSet());

        Map<UUID, Long> placeFollowsSince = followRepository.countFollowersSinceByTargetIds(TargetType.PLACE, placeIds, since);
        Map<UUID, Long> placeFavsSince = favoriteRepository.countFavoritesSinceByTargetIds(TargetType.PLACE, placeIds, since);
        Map<UUID, Long> placeFollowersTotal = followRepository.countFollowersByTargetIds(TargetType.PLACE, placeIds);

        Map<UUID, Long> eventFollowsSince = followRepository.countFollowersSinceByTargetIds(TargetType.EVENT, eventIds, since);
        Map<UUID, Long> eventFavsSince = favoriteRepository.countFavoritesSinceByTargetIds(TargetType.EVENT, eventIds, since);
        Map<UUID, Long> eventFollowersTotal = followRepository.countFollowersByTargetIds(TargetType.EVENT, eventIds);

        Map<UUID, Long> productFavsSince = favoriteRepository.countFavoritesSinceByTargetIds(TargetType.PLACE, productIds, since);
        Map<UUID, Long> serviceFavsSince = favoriteRepository.countFavoritesSinceByTargetIds(TargetType.PLACE, serviceIds, since);

        // 4. Build FeedItems using pre-fetched maps
        List<FeedItem> items = new ArrayList<>();

        places.stream()
                .map(p -> placeToFeedItem(p, placeFollowsSince, placeFavsSince, placeFollowersTotal, photos))
                .filter(f -> f.getRecentEngagement() != null && f.getRecentEngagement() > 0)
                .forEach(items::add);

        events.stream()
                .map(e -> eventToFeedItem(e, eventFollowsSince, eventFavsSince, eventFollowersTotal, photos))
                .filter(f -> f.getRecentEngagement() != null && f.getRecentEngagement() > 0)
                .forEach(items::add);

        products.stream()
                .map(p -> productToFeedItem(p, productFavsSince, photos))
                .filter(f -> f.getRecentEngagement() != null && f.getRecentEngagement() > 0)
                .forEach(items::add);

        services.stream()
                .map(s -> serviceToFeedItem(s, serviceFavsSince, photos))
                .filter(f -> f.getRecentEngagement() != null && f.getRecentEngagement() > 0)
                .forEach(items::add);

        // Sort by engagement descending
        return items.stream()
                .sorted(Comparator.comparingLong(
                        (FeedItem f) -> f.getRecentEngagement() != null ? f.getRecentEngagement() : 0L)
                        .reversed())
                .limit(limit)
                .toList();
    }

    private FeedItem placeToFeedItem(Place p,
                                     Map<UUID, Long> followsSince,
                                     Map<UUID, Long> favsSince,
                                     Map<UUID, Long> followersTotal,
                                     Map<String, String> photos) {
        long recentFollows = followsSince.getOrDefault(p.getId(), 0L);
        long recentFavs = favsSince.getOrDefault(p.getId(), 0L);
        long engagement = recentFollows + recentFavs;
        long totalFollowers = followersTotal.getOrDefault(p.getId(), 0L);

        String ownerPhotoUrl = photos.get(p.getAliasName());
        String detail = buildDetail(recentFollows, recentFavs);

        return FeedItem.builder()
                .slug(p.getAliasName())
                .type(FeedItemType.PLACE)
                .title(p.getName())
                .subtitle(p.getCategory() != null ? p.getCategoryName(null) : null)
                .thumbnailUrl(p.getPhotoUrl())
                .ownerAliasName(p.getAliasName())
                .ownerPhotoUrl(ownerPhotoUrl)
                .followerCount(totalFollowers)
                .recentEngagement(engagement)
                .isLive(p.isOpen())
                .evidenceTag("trending")
                .evidenceDetail(detail)
                .build();
    }

    private FeedItem eventToFeedItem(Event e,
                                     Map<UUID, Long> followsSince,
                                     Map<UUID, Long> favsSince,
                                     Map<UUID, Long> followersTotal,
                                     Map<String, String> photos) {
        long recentFollows = followsSince.getOrDefault(e.getId(), 0L);
        long recentFavs = favsSince.getOrDefault(e.getId(), 0L);
        long engagement = recentFollows + recentFavs;
        long totalFollowers = followersTotal.getOrDefault(e.getId(), 0L);

        String ownerPhotoUrl = photos.get(e.getAliasName());
        String detail = buildDetail(recentFollows, recentFavs);
        Instant createdAt = e.getStartDate() != null
                ? e.getStartDate().toInstant(ZoneOffset.UTC) : null;

        return FeedItem.builder()
                .slug(e.getAliasName())
                .type(FeedItemType.EVENT)
                .title(e.getName())
                .subtitle(e.getStartDate() != null ? e.getStartDate().toString() : null)
                .thumbnailUrl(e.getPhotoUrl())
                .ownerAliasName(e.getAliasName())
                .ownerPhotoUrl(ownerPhotoUrl)
                .createdAt(createdAt)
                .followerCount(totalFollowers)
                .recentEngagement(engagement)
                .isLive(e.isHappening())
                .evidenceTag("trending")
                .evidenceDetail(detail)
                .build();
    }

    private FeedItem productToFeedItem(Product p,
                                       Map<UUID, Long> favsSince,
                                       Map<String, String> photos) {
        long recentFavs = favsSince.getOrDefault(p.getId(), 0L);
        long engagement = recentFavs;

        String thumbnail = (p.getPhotoUrls() != null && !p.getPhotoUrls().isEmpty())
                ? p.getPhotoUrls().get(0) : null;
        String subtitle = p.getPrice() != null
                ? p.getPrice().toPlainString() + " " + p.getCurrency()
                : null;
        String ownerAliasName = p.getOwnerAliasName();
        String ownerPhotoUrl = photos.get(ownerAliasName);

        return FeedItem.builder()
                .slug(p.getSlug())
                .type(FeedItemType.PRODUCT)
                .title(p.getTitle())
                .subtitle(subtitle)
                .thumbnailUrl(thumbnail)
                .ownerAliasName(ownerAliasName)
                .ownerPhotoUrl(ownerPhotoUrl)
                .createdAt(p.getCreatedAt())
                .recentEngagement(engagement)
                .evidenceTag("trending")
                .evidenceDetail(recentFavs > 0 ? "+" + recentFavs + " favs this week" : null)
                .build();
    }

    private FeedItem serviceToFeedItem(Service s,
                                       Map<UUID, Long> favsSince,
                                       Map<String, String> photos) {
        long recentFavs = favsSince.getOrDefault(s.getId(), 0L);
        long engagement = recentFavs;

        String thumbnail = (s.getPhotoUrls() != null && !s.getPhotoUrls().isEmpty())
                ? s.getPhotoUrls().get(0) : null;
        String subtitle = s.getPrice() != null
                ? s.getPrice().toPlainString() + " " + s.getCurrency()
                : null;
        String ownerAliasName = s.getOwnerAlias() != null ? s.getOwnerAlias().getAliasName() : null;
        String ownerPhotoUrl = photos.get(ownerAliasName);

        return FeedItem.builder()
                .slug(s.getSlug())
                .type(FeedItemType.SERVICE)
                .title(s.getTitle())
                .subtitle(subtitle)
                .thumbnailUrl(thumbnail)
                .ownerAliasName(ownerAliasName)
                .ownerPhotoUrl(ownerPhotoUrl)
                .createdAt(s.getCreatedAt())
                .recentEngagement(engagement)
                .evidenceTag("trending")
                .evidenceDetail(recentFavs > 0 ? "+" + recentFavs + " favs this week" : null)
                .build();
    }

    private String buildDetail(long follows, long favs) {
        List<String> parts = new ArrayList<>();
        if (follows > 0) parts.add("+" + follows + " followers");
        if (favs > 0) parts.add("+" + favs + " favs");
        if (parts.isEmpty()) return null;
        return String.join(" · ", parts) + " this week";
    }
}
