package com.wheres.api.eventDocument.infrastructure.mapper;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.eventDocument.domain.entity.EventDocument;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

@Mapper(componentModel = "spring")
public interface EventDocumentMapper {

    /**
     * Converts the domain entity Event to its search document representation.
     *
     * @param event The domain entity Event.
     * @return The EventDocument ready to be indexed.
     */
    @Mapping(source = "event.id", target = "id")
    @Mapping(source = "event.profile.name", target = "name")
    @Mapping(source = "event.profile.description", target = "description")
    @Mapping(source = "event.profile.photoUrl", target = "photoUrl")
    @Mapping(source = "event.alias.aliasName", target = "aliasName")
    @Mapping(source = "event.startDate", target = "startDate")
    @Mapping(source = "event.endDate", target = "endDate")
    @Mapping(source = "event.eventType", target = "eventType")
    @Mapping(source = "event.status", target = "status")
    @Mapping(source = "event", target = "placeName", qualifiedByName = "mapPlaceName")
    @Mapping(source = "event", target = "address", qualifiedByName = "mapAddress")
    @Mapping(source = "followerCount", target = "followerCount")
    @Mapping(source = "event.tags", target = "tags")
    @Mapping(source = "event", target = "latitude", qualifiedByName = "mapLatitude")
    @Mapping(source = "event", target = "longitude", qualifiedByName = "mapLongitude")
    @Mapping(source = "event", target = "location", qualifiedByName = "mapLocation")
    EventDocument toDocument(Event event, Long followerCount);
    
    @Named("mapPlaceName")
    default String mapPlaceName(Event event) {
        if (event.getPlace() != null && event.getPlace().getProfile() != null) {
            return event.getPlace().getProfile().getName();
        }
        return null;
    }
    
    @Named("mapAddress")
    default String mapAddress(Event event) {
        // First try to get address from the event's linked place
        if (event.getPlace() != null && event.getPlace().getAddress() != null) {
            return event.getPlace().getAddress().getDisplayAddressOrFallback();
        }
        // Then try the event's direct address (for events not linked to a place)
        if (event.getAddress() != null) {
            return event.getAddress().getDisplayAddressOrFallback();
        }
        return null;
    }

    @Named("mapLatitude")
    default Double mapLatitude(Event event) {
        Address addr = null;
        if (event.getPlace() != null && event.getPlace().getAddress() != null) {
            addr = event.getPlace().getAddress();
        } else if (event.getAddress() != null) {
            addr = event.getAddress();
        }
        return (addr != null && addr.getLatitude() != null) ? addr.getLatitude().doubleValue() : null;
    }

    @Named("mapLongitude")
    default Double mapLongitude(Event event) {
        Address addr = null;
        if (event.getPlace() != null && event.getPlace().getAddress() != null) {
            addr = event.getPlace().getAddress();
        } else if (event.getAddress() != null) {
            addr = event.getAddress();
        }
        return (addr != null && addr.getLongitude() != null) ? addr.getLongitude().doubleValue() : null;
    }

    @Named("mapLocation")
    default GeoPoint mapLocation(Event event) {
        Address addr = null;
        if (event.getPlace() != null && event.getPlace().getAddress() != null) {
            addr = event.getPlace().getAddress();
        } else if (event.getAddress() != null) {
            addr = event.getAddress();
        }
        if (addr == null || addr.getLatitude() == null || addr.getLongitude() == null) {
            return null;
        }
        return new GeoPoint(addr.getLatitude().doubleValue(), addr.getLongitude().doubleValue());
    }
}
