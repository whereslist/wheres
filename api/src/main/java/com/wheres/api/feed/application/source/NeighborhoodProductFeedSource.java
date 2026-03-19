package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.NeighborhoodFeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.infrastructure.persistence.ProductEntity;
import com.wheres.api.product.infrastructure.persistence.SpringDataProductRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class NeighborhoodProductFeedSource implements NeighborhoodFeedSource {

    private final SpringDataProductRepository productRepository;
    private final AliasPhotoResolver aliasPhotoResolver;
    private final com.wheres.api.product.infrastructure.mapper.ProductMapper productMapper;

    public NeighborhoodProductFeedSource(SpringDataProductRepository productRepository,
                                      AliasPhotoResolver aliasPhotoResolver,
                                      com.wheres.api.product.infrastructure.mapper.ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.aliasPhotoResolver = aliasPhotoResolver;
        this.productMapper = productMapper;
    }

    @Override
    public List<FeedItem> getItems(NeighborhoodFeedContext context, int limit) {
        List<Product> products = productRepository.findNearbyActive(
                context.latitude().doubleValue(),
                context.longitude().doubleValue(),
                context.radiusKm(),
                context.maxAgeDays(),
                PageRequest.of(0, limit)).stream()
                .map(productMapper::toDomain).toList();

        Map<String, AliasType> photoKeys = new HashMap<>();
        products.forEach(p -> {
            String ownerAlias = p.getOwnerAliasName();
            if (ownerAlias != null) {
                AliasType t = p.getOwnerAlias() != null ? p.getOwnerAlias().getAliasType() : AliasType.PERSON;
                photoKeys.put(ownerAlias, t);
            }
        });
        Map<String, String> photos = aliasPhotoResolver.resolveAll(photoKeys);

        return products.stream()
                .map(p -> toFeedItem(p, photos))
                .toList();
    }

    private FeedItem toFeedItem(Product p, Map<String, String> photos) {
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
                .build();
    }
}
