package com.wheres.api.feed.application.resolver;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.repository.PlaceRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Resolves the profile photo path of an alias owner (Person, Place or Event)
 * given their alias name and type. Returns an unsigned storage path — callers
 * are responsible for signing it via StorageGateway.
 */
@Component
public class AliasPhotoResolver {

    private final PersonRepository personRepository;
    private final PlaceRepository placeRepository;
    private final EventRepository eventRepository;

    public AliasPhotoResolver(PersonRepository personRepository,
                               PlaceRepository placeRepository,
                               EventRepository eventRepository) {
        this.personRepository = personRepository;
        this.placeRepository  = placeRepository;
        this.eventRepository  = eventRepository;
    }

    public Optional<String> resolve(String aliasName, AliasType type) {
        if (aliasName == null || type == null) return Optional.empty();
        return switch (type) {
            case PERSON -> personRepository.findPhotoUrlByAliasName(aliasName);
            case PLACE  -> placeRepository.findPhotoUrlByAliasName(aliasName);
            case EVENT  -> eventRepository.findPhotoUrlByAliasName(aliasName);
        };
    }
}
