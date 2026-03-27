package com.wheres.api.serviceProvider.infrastructure.mapper;

import com.wheres.api.address.infrastructure.mapper.AddressMapper;
import com.wheres.api.alias.infrastructure.mapper.AliasMapper;
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.serviceProvider.infrastructure.persistence.ServiceProviderEntity;
import com.wheres.api.serviceProvider.infrastructure.persistence.ServiceProviderPhotoEntity;
import com.wheres.api.review.infrastructure.mapper.ReviewSummaryMapper;
import com.wheres.api.shared.feature.infrastructure.mapper.ProfileMapper;
import org.mapstruct.InheritInverseConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Comparator;
import java.util.List;

@Mapper(componentModel = "spring", uses = {ProfileMapper.class, AliasMapper.class, ReviewSummaryMapper.class, AddressMapper.class,
        com.wheres.api.category.infrastructure.mapper.CategoryMapper.class, com.wheres.api.shared.feature.infrastructure.mapper.ContactInfoMapper.class})
public interface ServiceProviderMapper {

    @Mapping(source = "aliasEntity", target = "alias")
    @Mapping(source = "reviewSummary", target = "reviewSummary")
    @Mapping(source = "addressEntity", target = "address")
    @Mapping(source = "categoryEntity", target = "category")
    @Mapping(target = "galleryUrls", expression = "java(toGalleryUrls(entity.getGallery()))")
    ServiceProvider toDomain(ServiceProviderEntity entity);

    @InheritInverseConfiguration
    @Mapping(source = "category", target = "categoryEntity")
    @Mapping(target = "gallery", ignore = true)
    ServiceProviderEntity toEntity(ServiceProvider profile);

    default List<String> toGalleryUrls(List<ServiceProviderPhotoEntity> photos) {
        if (photos == null) return List.of();
        return photos.stream()
                .sorted(Comparator.comparingInt(ServiceProviderPhotoEntity::getDisplayOrder))
                .map(ServiceProviderPhotoEntity::getUrl)
                .toList();
    }
}
