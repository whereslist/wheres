package com.wheres.api.feed.application.source;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.feed.domain.entity.FeedItem;
import com.wheres.api.feed.domain.model.FeedContext;
import com.wheres.api.feed.domain.model.FeedItemType;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.repository.ProductRepository;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ProductFeedSource implements FeedSource {

    private final ProductRepository productRepository;
    private final AliasPhotoResolver aliasPhotoResolver;

    public ProductFeedSource(ProductRepository productRepository,
                             AliasPhotoResolver aliasPhotoResolver) {
        this.productRepository = productRepository;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    @Override
    public List<FeedItem> getItems(FeedContext context, int limit) {
        List<Product> products = productRepository
                .findActiveListedByOwnerAliasNameIn(context.aliasNames(), limit);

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
