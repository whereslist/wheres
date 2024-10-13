package com.whereslist.api.place.control;

import com.whereslist.api.place.boundary.PlaceResponseDTO;
import com.whereslist.api.place.entity.Place;
import org.springframework.stereotype.Component;

@Component
public class PlaceResponseMapper {

    public PlaceResponseDTO toDTO(Place place) {
        if (place == null) {
            return null;
        }
        return new PlaceResponseDTO(place.getId(), place.getName(), null, place.getAlias().getAliasName(), place.getDescription());
    }

}
