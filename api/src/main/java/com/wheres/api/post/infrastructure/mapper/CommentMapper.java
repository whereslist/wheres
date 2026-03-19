package com.wheres.api.post.infrastructure.mapper;

import com.wheres.api.alias.infrastructure.mapper.AliasMapper;
import com.wheres.api.post.domain.entity.Comment;
import com.wheres.api.post.infrastructure.persistence.CommentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {AliasMapper.class})
public interface CommentMapper {

    @Mapping(source = "ownerAlias", target = "ownerAlias")
    Comment toDomain(CommentEntity entity);

    @Mapping(source = "ownerAlias", target = "ownerAlias")
    @Mapping(target = "id", ignore = true)
    CommentEntity toEntity(Comment domain);
}
