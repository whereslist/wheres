package com.wheres.api.service.infrastructure.mapper;

import com.wheres.api.address.infrastructure.mapper.AddressMapper;
import com.wheres.api.alias.infrastructure.mapper.AliasMapper;
import com.wheres.api.category.infrastructure.mapper.CategoryMapper;
import com.wheres.api.place.infrastructure.mapper.PlaceMapper;
import com.wheres.api.review.infrastructure.mapper.ReviewSummaryMapper;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.infrastructure.persistence.ServiceEntity;
import com.wheres.api.service.infrastructure.persistence.ServicePhotoEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Currency;
import java.util.List;

@Mapper(componentModel = "spring", uses = {PlaceMapper.class, AddressMapper.class, AliasMapper.class, CategoryMapper.class, ReviewSummaryMapper.class, com.wheres.api.shared.feature.infrastructure.mapper.ContactInfoMapper.class})
public interface ServiceMapper {

    @Mapping(target = "photoUrls", expression = "java(toPhotoUrls(entity.getPhotos()))")
    @Mapping(target = "price", expression = "java(entity.getPrice() != null ? entity.getPrice().getPrice() : null)")
    @Mapping(target = "currency", expression = "java(entity.getPrice() != null && entity.getPrice().getCurrency() != null ? entity.getPrice().getCurrency().getCurrencyCode() : null)")
    @Mapping(source = "placeEntity", target = "place")
    @Mapping(source = "addressEntity", target = "address")
    @Mapping(source = "ownerAlias", target = "ownerAlias")
    @Mapping(source = "categoryEntity", target = "category")
    @Mapping(target = "availabilityRules", ignore = true)
    @Mapping(target = "availabilityOverrides", ignore = true)
    Service toDomain(ServiceEntity entity);

    @Mapping(target = "price", expression = "java(toPriceEmbeddable(domain.getPrice(), domain.getCurrency()))")
    @Mapping(target = "photos", ignore = true)
    @Mapping(source = "place", target = "placeEntity")
    @Mapping(source = "address", target = "addressEntity")
    @Mapping(source = "ownerAlias", target = "ownerAlias")
    @Mapping(source = "category", target = "categoryEntity")
    ServiceEntity toEntity(Service domain);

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

    default List<String> toPhotoUrls(List<ServicePhotoEntity> photos) {
        if (photos == null) return List.of();
        return photos.stream()
                .sorted(Comparator.comparingInt(ServicePhotoEntity::getDisplayOrder))
                .map(ServicePhotoEntity::getUrl)
                .toList();
    }
}
