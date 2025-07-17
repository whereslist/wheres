package com.whereslist.api.placeOwner.infrastructure.mapper;

import com.whereslist.api.placeOwner.domain.entity.PlaceOwner;
import com.whereslist.api.placeOwner.infrastructure.persistence.PlaceOwnerEntity;
import org.springframework.stereotype.Component;

@Component
public class PlaceOwnerMapper {

    public static PlaceOwnerEntity toEntity(PlaceOwner placeOwner) {
        if (placeOwner == null) {
            return null;
        }

        var placeOwnerEntity = new PlaceOwnerEntity();

        if (placeOwner.getId() != null) {
            placeOwnerEntity.setId(placeOwner.getId());
        }
        if (placeOwner.getAccount() != null) {
            placeOwnerEntity.setAccount(placeOwner.getAccount());
        }

        return placeOwnerEntity;
    }

    public static PlaceOwner toDomain(PlaceOwnerEntity entity) {
        if (entity == null) {
            return null;
        }

        var placeOwner = new PlaceOwner();

        if (entity.getId() != null) {
            placeOwner.setId(entity.getId());
        }
        if (entity.getAccount() != null) {
            placeOwner.setAccount(entity.getAccount());
        }

        return placeOwner;
    }
}
