package com.wheres.api.product.infrastructure.mapper;

import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.infrastructure.persistence.ProductEntity;
import com.wheres.api.product.infrastructure.persistence.ProductPhotoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Comparator;
import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "photoUrls", expression = "java(toPhotoUrls(entity.getPhotos()))")
    Product toDomain(ProductEntity entity);

    @Mapping(target = "photos", ignore = true)
    ProductEntity toEntity(Product domain);

    default List<String> toPhotoUrls(List<ProductPhotoEntity> photos) {
        if (photos == null) return List.of();
        return photos.stream()
                .sorted(Comparator.comparingInt(ProductPhotoEntity::getDisplayOrder))
                .map(ProductPhotoEntity::getUrl)
                .toList();
    }
}
