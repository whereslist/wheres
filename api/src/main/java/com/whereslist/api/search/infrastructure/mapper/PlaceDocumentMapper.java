package com.whereslist.api.search.infrastructure.mapper;

import com.whereslist.api.place.domain.entity.Place;
import com.whereslist.api.search.domain.entity.PlaceDocument;
import org.springframework.stereotype.Component;

@Component
public class PlaceDocumentMapper {

    public PlaceDocument toDocument(Place place) {
        if (place == null) {
            return null;
        }
        var placeDocument = new PlaceDocument();
        if (place.getId() != null) {
            placeDocument.setId(place.getId());
        }
        if (place.getAlias() != null && place.getAlias().getAliasName() != null) {
            placeDocument.setAlias(place.getAlias().getAliasName());
        }
        if (place.getName() != null) {
            placeDocument.setName(place.getName());
        }
        if (place.getDescription() != null) {
            placeDocument.setDescription(place.getDescription());
        }
        return placeDocument;
    }
}
