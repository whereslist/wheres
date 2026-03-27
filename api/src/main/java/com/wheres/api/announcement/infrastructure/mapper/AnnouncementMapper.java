package com.wheres.api.announcement.infrastructure.mapper;

import com.wheres.api.address.infrastructure.mapper.AddressMapper;
import com.wheres.api.alias.infrastructure.mapper.AliasMapper;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.infrastructure.persistence.AnnouncementEntity;
import com.wheres.api.announcement.infrastructure.persistence.AnnouncementPhotoEntity;
import com.wheres.api.place.infrastructure.mapper.PlaceMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Comparator;
import java.util.List;

@Mapper(componentModel = "spring", uses = {PlaceMapper.class, AddressMapper.class, AliasMapper.class, com.wheres.api.shared.feature.infrastructure.mapper.ContactInfoMapper.class})
public interface AnnouncementMapper {

    @Mapping(target = "photoUrls", expression = "java(toPhotoUrls(entity.getPhotos()))")
    @Mapping(source = "placeEntity", target = "place")
    @Mapping(source = "addressEntity", target = "address")
    @Mapping(source = "ownerAlias", target = "ownerAlias")
    Announcement toDomain(AnnouncementEntity entity);

    @Mapping(target = "photos", ignore = true)
    @Mapping(source = "place", target = "placeEntity")
    @Mapping(source = "address", target = "addressEntity")
    @Mapping(source = "ownerAlias", target = "ownerAlias")
    AnnouncementEntity toEntity(Announcement domain);

    default List<String> toPhotoUrls(List<AnnouncementPhotoEntity> photos) {
        if (photos == null) return List.of();
        return photos.stream()
                .sorted(Comparator.comparingInt(AnnouncementPhotoEntity::getDisplayOrder))
                .map(AnnouncementPhotoEntity::getUrl)
                .toList();
    }
}
