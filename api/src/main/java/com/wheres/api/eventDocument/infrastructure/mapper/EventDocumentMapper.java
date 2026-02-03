package com.wheres.api.eventDocument.infrastructure.mapper;

import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.eventDocument.domain.entity.EventDocument;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface EventDocumentMapper {

    /**
     * Converts the domain entity Event to its search document representation.
     *
     * @param event The domain entity Event.
     * @return The EventDocument ready to be indexed.
     */
    @Mapping(source = "id", target = "id")
    @Mapping(source = "profile.name", target = "name")
    @Mapping(source = "profile.description", target = "description")
    @Mapping(source = "profile.photoUrl", target = "photoUrl")
    @Mapping(source = "alias.aliasName", target = "aliasName")
    @Mapping(source = "startDate", target = "startDate")
    @Mapping(source = "endDate", target = "endDate")
    @Mapping(source = "eventType", target = "eventType")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "event", target = "placeName", qualifiedByName = "mapPlaceName")
    @Mapping(source = "event", target = "address", qualifiedByName = "mapAddress")
    EventDocument toDocument(Event event);
    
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
            return event.getPlace().getAddress().getFormattedAddress();
        }
        // Then try the event's direct address (for events not linked to a place)
        if (event.getAddress() != null) {
            return event.getAddress().getFormattedAddress();
        }
        return null;
    }
}
