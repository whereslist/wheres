package com.wheres.api.placeDocument.infrastructure.infrastructure.mapper;

import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.placeDocument.domain.entity.PlaceDocument;
import com.wheres.api.review.domain.entity.ReviewSummary;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Locale;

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
    @Mapping(source = "profile.photoUrl", target = "photoUrl")
    @Mapping(source = "alias.aliasName", target = "aliasName")
    @Mapping(source = "id", target = "id")
    @Mapping(source = "place", target = "category", qualifiedByName = "mapCategory")
    @Mapping(source = "address.formattedAddress", target = "address")
    @Mapping(source = "reviewSummary", target = "rating", qualifiedByName = "mapRating")
    @Mapping(source = "reviewSummary", target = "priceRange", qualifiedByName = "mapPriceRange")
    PlaceDocument toDocument(Place place);
    
    @Named("mapCategory")
    default String mapCategory(Place place) {
        if (place.getCategory() == null || place.getCategory().getText() == null) {
            return null;
        }
        // Use English locale as default for indexing
        return place.getCategory().getName(Locale.ENGLISH);
    }

    @Named("mapRating")
    default Integer mapRating(ReviewSummary reviewSummary) {
        if (reviewSummary == null) {
            return null;
        }
        return reviewSummary.getScore();
    }

    @Named("mapPriceRange")
    default String mapPriceRange(ReviewSummary reviewSummary) {
        if (reviewSummary == null || reviewSummary.getPriceRange() == null) {
            return null;
        }
        return reviewSummary.getPriceRange().name();
    }
}