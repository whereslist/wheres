package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.infrastructure.mapper.EventMapper;
import com.wheres.api.event.infrastructure.persistence.SpringDataEventRepository;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.CommunityFeedContext;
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
import java.util.List;

/**
 * "Novidades" — everything created/published in the last 3 days nearby.
 * Items carry {@code evidenceTag="new"} and a relative-time detail.
 */
@Component
public class NewNearbyFeedSource implements SectionedCommunityFeedSource {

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
    public List<FeedItem> getItems(CommunityFeedContext context, int limit) {
        double lat = context.latitude().doubleValue();
        double lon = context.longitude().doubleValue();
        double radius = context.radiusKm();
        PageRequest page = PageRequest.of(0, limit);

        List<FeedItem> items = new ArrayList<>();

        // Products created in last 3 days
        productRepository.findNearbyActive(lat, lon, radius, FRESHNESS_DAYS, page)
                .stream()
                .map(productMapper::toDomain)
                .map(this::productToFeedItem)
                .forEach(items::add);

        // Services created in last 3 days
        serviceRepository.findNearbyActive(lat, lon, radius, FRESHNESS_DAYS, page)
                .stream()
                .map(serviceMapper::toDomain)
                .map(this::serviceToFeedItem)
                .forEach(items::add);

        // Events starting/published in last 3 days
        eventRepository.findNearbyPublished(lat, lon, radius, FRESHNESS_DAYS, page)
                .stream()
                .map(eventMapper::toDomain)
                .map(this::eventToFeedItem)
                .forEach(items::add);

        // Sort by most recent first and limit
        return items.stream()
                .sorted(Comparator.comparing(FeedItem::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(limit)
                .toList();
    }

    private FeedItem productToFeedItem(Product p) {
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
                .price(p.getPrice())
                .currency(p.getCurrency())
                .evidenceTag("new")
                .evidenceDetail(relativeTime(p.getCreatedAt()))
                .build();
    }

    private FeedItem serviceToFeedItem(Service s) {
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
                .price(s.getPrice())
                .currency(s.getCurrency())
                .evidenceTag("new")
                .evidenceDetail(relativeTime(s.getCreatedAt()))
                .build();
    }

    private FeedItem eventToFeedItem(Event e) {
        String ownerPhotoUrl = aliasPhotoResolver.resolve(e.getAliasName(), AliasType.EVENT).orElse(null);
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
