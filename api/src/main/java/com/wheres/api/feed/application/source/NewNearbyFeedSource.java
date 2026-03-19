package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.infrastructure.mapper.EventMapper;
import com.wheres.api.event.infrastructure.persistence.SpringDataEventRepository;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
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

/**
 * "Novidades" — everything created/published in the last 3 days nearby.
 * Items carry {@code evidenceTag="new"} and a relative-time detail.
 */
@Component
public class NewNearbyFeedSource implements SectionedNeighborhoodFeedSource {

    private static final int FRESHNESS_DAYS = 3;

    private final SpringDataProductRepository productRepository;
    private final SpringDataServiceRepository serviceRepository;
    private final SpringDataEventRepository eventRepository;
    private final ProductMapper productMapper;
    private final ServiceMapper serviceMapper;
    private final EventMapper eventMapper;
    private final AliasPhotoResolver aliasPhotoResolver;

    public NewNearbyFeedSource(SpringDataProductRepository productRepository,
                               SpringDataServiceRepository serviceRepository,
                               SpringDataEventRepository eventRepository,
                               ProductMapper productMapper,
                               ServiceMapper serviceMapper,
                               EventMapper eventMapper,
                               AliasPhotoResolver aliasPhotoResolver) {
        this.productRepository = productRepository;
        this.serviceRepository = serviceRepository;
        this.eventRepository = eventRepository;
        this.productMapper = productMapper;
        this.serviceMapper = serviceMapper;
        this.eventMapper = eventMapper;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    @Override
    public String getSectionKey() {
        return "new_nearby";
    }

    @Override
    public int getOrder() {
        return 1;
    }

    @Override
    public List<FeedItem> getItems(NeighborhoodFeedContext context, int limit) {
        double lat = context.latitude().doubleValue();
        double lon = context.longitude().doubleValue();
        double radius = context.radiusKm();
        PageRequest page = PageRequest.of(0, limit);

        // 1. Collect domain objects
        List<Product> products = productRepository.findNearbyActive(lat, lon, radius, FRESHNESS_DAYS, page)
                .stream().map(productMapper::toDomain).toList();
        List<Service> services = serviceRepository.findNearbyActive(lat, lon, radius, FRESHNESS_DAYS, page)
                .stream().map(serviceMapper::toDomain).toList();
        List<Event> events = eventRepository.findNearbyPublished(lat, lon, radius, FRESHNESS_DAYS, page)
                .stream().map(eventMapper::toDomain).toList();

        // 2. Batch photo resolve (1 query instead of N)
        Map<String, AliasType> photoKeys = new HashMap<>();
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
        events.forEach(e -> photoKeys.put(e.getAliasName(), AliasType.EVENT));
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);

        // 3. Build FeedItems
        List<FeedItem> items = new ArrayList<>();
        products.stream().map(p -> productToFeedItem(p, photos)).forEach(items::add);
        services.stream().map(s -> serviceToFeedItem(s, photos)).forEach(items::add);
        events.stream().map(e -> eventToFeedItem(e, photos)).forEach(items::add);

        // Sort by most recent first and limit
        return items.stream()
                .sorted(Comparator.comparing(FeedItem::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(limit)
                .toList();
    }

    private FeedItem productToFeedItem(Product p, Map<String, String> photos) {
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
                .price(p.getPrice())
                .currency(p.getCurrency())
                .evidenceTag("new")
                .evidenceDetail(relativeTime(p.getCreatedAt()))
                .build();
    }

    private FeedItem serviceToFeedItem(Service s, Map<String, String> photos) {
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
                .price(s.getPrice())
                .currency(s.getCurrency())
                .evidenceTag("new")
                .evidenceDetail(relativeTime(s.getCreatedAt()))
                .build();
    }

    private FeedItem eventToFeedItem(Event e, Map<String, String> photos) {
        String ownerPhotoUrl = photos.get(e.getAliasName());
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
                .evidenceTag("new")
                .evidenceDetail(relativeTime(createdAt))
                .build();
    }

    private String relativeTime(Instant instant) {
        if (instant == null) return null;
        long hours = ChronoUnit.HOURS.between(instant, Instant.now());
        if (hours < 1) return "Just now";
        if (hours < 24) return hours + "h ago";
        long days = hours / 24;
        return days + "d ago";
    }
}
