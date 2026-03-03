package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.CommunityFeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.infrastructure.persistence.SpringDataServiceRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CommunityServiceFeedSource implements CommunityFeedSource {

    private final SpringDataServiceRepository serviceRepository;
    private final AliasPhotoResolver aliasPhotoResolver;
    private final com.wheres.api.service.infrastructure.mapper.ServiceMapper serviceMapper;

    public CommunityServiceFeedSource(SpringDataServiceRepository serviceRepository,
                                      AliasPhotoResolver aliasPhotoResolver,
                                      com.wheres.api.service.infrastructure.mapper.ServiceMapper serviceMapper) {
        this.serviceRepository = serviceRepository;
        this.aliasPhotoResolver = aliasPhotoResolver;
        this.serviceMapper = serviceMapper;
    }

    @Override
    public List<FeedItem> getItems(CommunityFeedContext context, int limit) {
        var entities = serviceRepository.findNearbyActive(
                context.latitude().doubleValue(),
                context.longitude().doubleValue(),
                context.radiusKm(),
                context.maxAgeDays(),
                PageRequest.of(0, limit));
        return entities.stream()
                .map(serviceMapper::toDomain)
                .map(this::toFeedItem)
                .toList();
    }

    private FeedItem toFeedItem(Service s) {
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
                .build();
    }
}
