package com.wheres.api.placeDocument.infrastructure.infrastructure.mapper;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.placeDocument.domain.entity.PlaceDocument;
import com.wheres.api.review.domain.entity.ReviewSummary;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.util.Locale;

@Mapper(componentModel = "spring")
public interface PlaceDocumentMapper {

    /**
     * Converts the domain entity Place to its search document representation.
     *
     * @param place The domain entity Place.
     * @return The PlaceDocument ready to be indexed.
     */
    @Mapping(source = "place.profile.name", target = "name")
    @Mapping(source = "place.profile.description", target = "description")
    @Mapping(source = "place.profile.photoUrl", target = "photoUrl")
    @Mapping(source = "place.alias.aliasName", target = "aliasName")
    @Mapping(source = "place.id", target = "id")
    @Mapping(source = "place", target = "category", qualifiedByName = "mapCategory")
    @Mapping(source = "place", target = "address", qualifiedByName = "mapAddress")
    @Mapping(source = "place.reviewSummary", target = "rating", qualifiedByName = "mapRating")
    @Mapping(source = "place.reviewSummary", target = "priceRange", qualifiedByName = "mapPriceRange")
    @Mapping(source = "followerCount", target = "followerCount")
    @Mapping(source = "place.placeFilter.commercial", target = "commercial")
    @Mapping(source = "place.placeFilter.mobile", target = "mobile")
    @Mapping(source = "place.placeFilter.nature", target = "nature")
    @Mapping(source = "place.placeFilter.residence", target = "residence")
    @Mapping(source = "place.placeFilter.publicSpace", target = "publicSpace")
    @Mapping(source = "place.tags", target = "tags")
    @Mapping(source = "place", target = "latitude", qualifiedByName = "mapLatitude")
    @Mapping(source = "place", target = "longitude", qualifiedByName = "mapLongitude")
    @Mapping(source = "place", target = "location", qualifiedByName = "mapLocation")
    PlaceDocument toDocument(Place place, Long followerCount);
    
    @Named("mapCategory")
    default String mapCategory(Place place) {
        if (place.getCategory() == null || place.getCategory().getText() == null) {
            return null;
        }
        // Use English locale as default for indexing
        return place.getCategory().getName(Locale.ENGLISH);
    }

    @Named("mapAddress")
    default String mapAddress(Place place) {
        var address = place.getEffectiveAddress();
        if (address == null) {
            return null;
        }
        return address.getDisplayAddressOrFallback();
    }

    @Named("mapRating")
    default Double mapRating(ReviewSummary reviewSummary) {
        if (reviewSummary == null || reviewSummary.getScore() == null) {
            return null;
        }
        // Use the Double score directly for the PlaceDocument
        return reviewSummary.getScore();
    }

    @Named("mapPriceRange")
    default String mapPriceRange(ReviewSummary reviewSummary) {
        if (reviewSummary == null || reviewSummary.getPriceRange() == null) {
            return null;
        }
        return reviewSummary.getPriceRange().name();
    }

    @Named("mapLatitude")
    default Double mapLatitude(Place place) {
        Address address = place.getEffectiveAddress();
        if (address != null && address.getLatitude() != null) {
            return address.getLatitude().doubleValue();
        }
        return null;
    }

    @Named("mapLongitude")
    default Double mapLongitude(Place place) {
        Address address = place.getEffectiveAddress();
        if (address != null && address.getLongitude() != null) {
            return address.getLongitude().doubleValue();
        }
        return null;
    }

    @Named("mapLocation")
    default GeoPoint mapLocation(Place place) {
        Address address = place.getEffectiveAddress();
        if (address != null && address.getLatitude() != null && address.getLongitude() != null) {
            return new GeoPoint(address.getLatitude().doubleValue(), address.getLongitude().doubleValue());
        }
        return null;
    }
}
