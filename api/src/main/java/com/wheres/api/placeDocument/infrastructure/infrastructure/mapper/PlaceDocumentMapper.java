package com.wheres.api.placeDocument.infrastructure.infrastructure.mapper;

import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.placeDocument.domain.entity.PlaceDocument;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PlaceDocumentMapper {

    /**
     * Converts the domain entity Place to its search document representation.
     *
     * @param place The domain entity Place.
     * @return The PlaceDocument ready to be indexed.
     */
    @Mapping(source = "profile.name", target = "name")
    @Mapping(source = "profile.description", target = "description")
    @Mapping(source = "alias.aliasName", target = "aliasName")
    @Mapping(source = "id", target = "id")
    PlaceDocument toDocument(Place place);
}