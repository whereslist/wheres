package com.wheres.api.post.infrastructure.mapper;

import com.wheres.api.address.infrastructure.mapper.AddressMapper;
import com.wheres.api.alias.infrastructure.mapper.AliasMapper;
import com.wheres.api.place.infrastructure.mapper.PlaceMapper;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.infrastructure.persistence.PostEntity;
import com.wheres.api.post.infrastructure.persistence.PostMentionEntity;
import com.wheres.api.post.infrastructure.persistence.PostPhotoEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@Mapper(componentModel = "spring", uses = {PlaceMapper.class, AddressMapper.class, AliasMapper.class})
public interface PostMapper {

    @Mapping(target = "photoUrls", expression = "java(toPhotoUrls(entity.getPhotos()))")
    @Mapping(target = "mentionedAliasNames", expression = "java(toMentionNames(entity.getMentions()))")
    @Mapping(source = "placeEntity", target = "place")
    @Mapping(source = "addressEntity", target = "address")
    @Mapping(source = "ownerAlias", target = "ownerAlias")
    Post toDomain(PostEntity entity);

    @Mapping(target = "photos", ignore = true)
    @Mapping(target = "mentions", ignore = true)
    @Mapping(source = "place", target = "placeEntity")
    @Mapping(source = "address", target = "addressEntity")
    @Mapping(source = "ownerAlias", target = "ownerAlias")
    PostEntity toEntity(Post domain);

    default List<String> toPhotoUrls(Collection<PostPhotoEntity> photos) {
        if (photos == null) return List.of();
        return photos.stream()
                .sorted(Comparator.comparingInt(PostPhotoEntity::getDisplayOrder))
                .map(PostPhotoEntity::getUrl)
                .toList();
    }

    default List<String> toMentionNames(Collection<PostMentionEntity> mentions) {
        if (mentions == null) return List.of();
        return mentions.stream()
                .map(PostMentionEntity::getAliasName)
                .toList();
    }
}
