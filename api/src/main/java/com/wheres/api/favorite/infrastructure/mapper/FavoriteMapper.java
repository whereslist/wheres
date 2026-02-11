package com.wheres.api.favorite.infrastructure.mapper;

import com.wheres.api.favorite.domain.entity.Favorite;
import com.wheres.api.favorite.infrastructure.persistence.FavoriteEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FavoriteMapper {
    Favorite toDomain(FavoriteEntity entity);

    FavoriteEntity toEntity(Favorite domain);
}
