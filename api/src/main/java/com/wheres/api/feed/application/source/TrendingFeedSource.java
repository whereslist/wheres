package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.infrastructure.mapper.EventMapper;
import com.wheres.api.event.infrastructure.persistence.SpringDataEventRepository;
import com.wheres.api.favorite.domain.repository.FavoriteRepository;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.CommunityFeedContext;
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
import java.util.List;

/**
 * "Em alta" — items with the highest recent engagement (follows + favorites)
 * in a 7-day window. Sorted by combined engagement score descending.
 */
@Component
public class TrendingFeedSource implements SectionedCommunityFeedSource {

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
    public List<FeedItem> getItems(CommunityFeedContext context, int limit) {
        double lat = context.latitude().doubleValue();
        double lon = context.longitude().doubleValue();
        double radius = context.radiusKm();
        Instant since = Instant.now().minus(TRENDING_WINDOW_DAYS, ChronoUnit.DAYS);
        PageRequest page = PageRequest.of(0, limit * 2);

        List<FeedItem> items = new ArrayList<>();

        // Places
        placeRepository.findNearby(lat, lon, radius, page).stream()
                .map(placeMapper::toDomain)
                .map(p -> placeToFeedItem(p, since))
                .filter(f -> f.getRecentEngagement() != null && f.getRecentEngagement() > 0)
                .forEach(items::add);

        // Events
        eventRepository.findNearbyPublished(lat, lon, radius, context.maxAgeDays(), page).stream()
                .map(eventMapper::toDomain)
                .map(e -> eventToFeedItem(e, since))
                .filter(f -> f.getRecentEngagement() != null && f.getRecentEngagement() > 0)
                .forEach(items::add);

        // Products (no TargetType for follow, use favorites only)
        productRepository.findNearbyActive(lat, lon, radius, context.maxAgeDays(), page).stream()
                .map(productMapper::toDomain)
                .map(p -> productToFeedItem(p, since))
                .filter(f -> f.getRecentEngagement() != null && f.getRecentEngagement() > 0)
                .forEach(items::add);

        // Services (no TargetType for follow, use favorites only)
        serviceRepository.findNearbyActive(lat, lon, radius, context.maxAgeDays(), page).stream()
                .map(serviceMapper::toDomain)
                .map(s -> serviceToFeedItem(s, since))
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

    private FeedItem placeToFeedItem(Place p, Instant since) {
        long recentFollows = followRepository.countFollowersSince(TargetType.PLACE, p.getId(), since);
        long recentFavs = favoriteRepository.countFavoritesSince(
                TargetType.PLACE, p.getId(), since);
        long engagement = recentFollows + recentFavs;
        long totalFollowers = followRepository.countFollowers(TargetType.PLACE, p.getId());

        String ownerPhotoUrl = aliasPhotoResolver.resolve(p.getAliasName(), AliasType.PLACE).orElse(null);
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

    private FeedItem eventToFeedItem(Event e, Instant since) {
        long recentFollows = followRepository.countFollowersSince(TargetType.EVENT, e.getId(), since);
        long recentFavs = favoriteRepository.countFavoritesSince(
                TargetType.EVENT, e.getId(), since);
        long engagement = recentFollows + recentFavs;
        long totalFollowers = followRepository.countFollowers(TargetType.EVENT, e.getId());

        String ownerPhotoUrl = aliasPhotoResolver.resolve(e.getAliasName(), AliasType.EVENT).orElse(null);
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

    private FeedItem productToFeedItem(Product p, Instant since) {
        // Products don't have TargetType for follows — use favorites only
        long recentFavs = favoriteRepository.countFavoritesSince(
                TargetType.PLACE, p.getId(), since); // products are favorited as generic items
        long engagement = recentFavs;

        String thumbnail = (p.getPhotoUrls() != null && !p.getPhotoUrls().isEmpty())
                ? p.getPhotoUrls().get(0) : null;
        String subtitle = p.getPrice() != null
                ? p.getPrice().toPlainString() + " " + p.getCurrency()
                : null;
        String ownerAliasName = p.getOwnerAliasName();
        AliasType ownerType = p.getOwnerAlias() != null ? p.getOwnerAlias().getAliasType() : AliasType.PERSON;
        String ownerPhotoUrl = aliasPhotoResolver.resolve(ownerAliasName, ownerType).orElse(null);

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

    private FeedItem serviceToFeedItem(Service s, Instant since) {
        long recentFavs = favoriteRepository.countFavoritesSince(
                TargetType.PLACE, s.getId(), since);
        long engagement = recentFavs;

        String thumbnail = (s.getPhotoUrls() != null && !s.getPhotoUrls().isEmpty())
                ? s.getPhotoUrls().get(0) : null;
        String subtitle = s.getPrice() != null
                ? s.getPrice().toPlainString() + " " + s.getCurrency()
                : null;
        String ownerAliasName = s.getOwnerAlias() != null ? s.getOwnerAlias().getAliasName() : null;
        AliasType ownerType = s.getOwnerAlias() != null ? s.getOwnerAlias().getAliasType() : AliasType.PERSON;
        String ownerPhotoUrl = aliasPhotoResolver.resolve(ownerAliasName, ownerType).orElse(null);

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
