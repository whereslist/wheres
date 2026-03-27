package com.wheres.api.product.infrastructure.mapper;

import com.wheres.api.address.infrastructure.mapper.AddressMapper;
import com.wheres.api.alias.infrastructure.mapper.AliasMapper;
import com.wheres.api.place.infrastructure.mapper.PlaceMapper;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.infrastructure.persistence.ProductEntity;
import com.wheres.api.product.infrastructure.persistence.ProductPhotoEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Currency;
import java.util.List;

@Mapper(componentModel = "spring", uses = {PlaceMapper.class, AddressMapper.class, AliasMapper.class, com.wheres.api.shared.feature.infrastructure.mapper.ContactInfoMapper.class})
public interface ProductMapper {

    @Mapping(target = "photoUrls", expression = "java(toPhotoUrls(entity.getPhotos()))")
    @Mapping(target = "price", expression = "java(entity.getPrice() != null ? entity.getPrice().getPrice() : null)")
    @Mapping(target = "currency", expression = "java(entity.getPrice() != null && entity.getPrice().getCurrency() != null ? entity.getPrice().getCurrency().getCurrencyCode() : null)")
    @Mapping(source = "placeEntity", target = "place")
    @Mapping(source = "addressEntity", target = "address")
    @Mapping(source = "ownerAlias", target = "ownerAlias")
    Product toDomain(ProductEntity entity);

    @Mapping(target = "price", expression = "java(toPriceEmbeddable(domain.getPrice(), domain.getCurrency()))")
    @Mapping(target = "photos", ignore = true)
    @Mapping(source = "place", target = "placeEntity")
    @Mapping(source = "address", target = "addressEntity")
    @Mapping(source = "ownerAlias", target = "ownerAlias")
    ProductEntity toEntity(Product domain);

    default PriceEmbeddable toPriceEmbeddable(BigDecimal price, String currencyCode) {
        if (price == null) return null;
        PriceEmbeddable pe = new PriceEmbeddable();
        pe.setPrice(price);
        try {
            pe.setCurrency(Currency.getInstance(currencyCode != null ? currencyCode : "USD"));
        } catch (IllegalArgumentException ignored) {
            pe.setCurrency(Currency.getInstance("USD"));
        }
        return pe;
    }

    default List<String> toPhotoUrls(List<ProductPhotoEntity> photos) {
        if (photos == null) return List.of();
        return photos.stream()
                .sorted(Comparator.comparingInt(ProductPhotoEntity::getDisplayOrder))
                .map(ProductPhotoEntity::getUrl)
                .toList();
    }
}
