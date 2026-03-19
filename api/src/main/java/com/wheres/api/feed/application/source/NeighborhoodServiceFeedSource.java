package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.infrastructure.persistence.SpringDataServiceRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class NeighborhoodServiceFeedSource implements NeighborhoodFeedSource {

    private final SpringDataServiceRepository serviceRepository;
    private final AliasPhotoResolver aliasPhotoResolver;
    private final com.wheres.api.service.infrastructure.mapper.ServiceMapper serviceMapper;

    public NeighborhoodServiceFeedSource(SpringDataServiceRepository serviceRepository,
                                      AliasPhotoResolver aliasPhotoResolver,
                                      com.wheres.api.service.infrastructure.mapper.ServiceMapper serviceMapper) {
        this.serviceRepository = serviceRepository;
        this.aliasPhotoResolver = aliasPhotoResolver;
        this.serviceMapper = serviceMapper;
    }

    @Override
    public List<FeedItem> getItems(NeighborhoodFeedContext context, int limit) {
        List<Service> services = serviceRepository.findNearbyActive(
                context.latitude().doubleValue(),
                context.longitude().doubleValue(),
                context.radiusKm(),
                context.maxAgeDays(),
                PageRequest.of(0, limit)).stream()
                .map(serviceMapper::toDomain).toList();

        Map<String, AliasType> photoKeys = new HashMap<>();
        services.forEach(s -> {
            String ownerAlias = s.getOwnerAlias() != null ? s.getOwnerAlias().getAliasName() : null;
            if (ownerAlias != null) {
                photoKeys.put(ownerAlias, s.getOwnerAlias().getAliasType());
            }
        });
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);

        return services.stream()
                .map(s -> toFeedItem(s, photos))
                .toList();
    }

    private FeedItem toFeedItem(Service s, Map<String, String> photos) {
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
                .build();
    }
}
