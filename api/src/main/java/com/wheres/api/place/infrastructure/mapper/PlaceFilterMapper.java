package com.wheres.api.place.infrastructure.mapper;

import com.wheres.api.place.domain.model.PlaceFilter;
import com.wheres.api.place.infrastructure.persistence.PlaceFilterEmbeddable;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PlaceFilterMapper {

    PlaceFilter toDomain(PlaceFilterEmbeddable entity);

    PlaceFilterEmbeddable toEntity(PlaceFilter domain);
}
