package com.whereslist.api.place.infrastructure.mapper;

import com.whereslist.api.place.domain.entity.PlaceFilter;
import com.whereslist.api.place.infrastructure.persistence.PlaceFilterEntity;
import org.springframework.stereotype.Component;

@Component
public class PlaceFilterMapper {

    public static PlaceFilter toDomain(PlaceFilterEntity entity){
        if (entity == null) {
            return null;
        }
        var placeFilter = new PlaceFilter();
        placeFilter.setCommercial(entity.isCommercial());
        placeFilter.setMobile(entity.isMobile());
        placeFilter.setNature(entity.isNature());
        placeFilter.setResidence(entity.isResidence());
        placeFilter.setPublicSpace(entity.isPublicSpace());
        return placeFilter;
    }

    public static PlaceFilterEntity toEntity(PlaceFilter placeFilter){
        if (placeFilter == null) {
            return null;
        }
        var placeFilterEntity = new PlaceFilterEntity();
        placeFilterEntity.setCommercial(placeFilter.isCommercial());
        placeFilterEntity.setMobile(placeFilter.isMobile());
        placeFilterEntity.setNature(placeFilter.isNature());
        placeFilterEntity.setResidence(placeFilter.isResidence());
        placeFilterEntity.setPublicSpace(placeFilter.isPublicSpace());
        return placeFilterEntity;
    }
}
