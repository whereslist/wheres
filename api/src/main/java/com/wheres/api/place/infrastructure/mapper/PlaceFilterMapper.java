package com.wheres.api.place.infrastructure.mapper;

import com.wheres.api.place.domain.model.PlaceFilter;
import com.wheres.api.place.infrastructure.persistence.PlaceFilterEmbeddable;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PlaceFilterMapper {
    default PlaceFilter toDomain(PlaceFilterEmbeddable entity) {
        if (entity == null) {
            return new PlaceFilter();
        }
        return new PlaceFilter(
                entity.isCommercial(),
                entity.isMobile(),
                entity.isNature(),
                entity.isResidence(),
                entity.isPublicSpace()
        );
    }

    default PlaceFilterEmbeddable toEntity(PlaceFilter domain) {
        if (domain == null) {
            return new PlaceFilterEmbeddable();
        }
        return new PlaceFilterEmbeddable(
                domain.isCommercial(),
                domain.isMobile(),
                domain.isNature(),
                domain.isResidence(),
                domain.isPublicSpace()
        );
    }
}
