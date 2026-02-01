package com.wheres.api.eventDocument.infrastructure.mapper;

import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.eventDocument.domain.entity.EventDocument;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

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
    EventDocument toDocument(Event event);
}
