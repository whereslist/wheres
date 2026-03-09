package com.wheres.api.feed.application.resolver;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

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
    private final ServiceProviderRepository serviceProviderRepository;

    public AliasPhotoResolver(PersonRepository personRepository,
                               PlaceRepository placeRepository,
                               EventRepository eventRepository,
                               ServiceProviderRepository serviceProviderRepository) {
        this.personRepository = personRepository;
        this.placeRepository  = placeRepository;
        this.eventRepository  = eventRepository;
        this.serviceProviderRepository = serviceProviderRepository;
    }

    public Optional<String> resolve(String aliasName, AliasType type) {
        if (aliasName == null || type == null) return Optional.empty();
        return switch (type) {
            case PERSON       -> personRepository.findPhotoUrlByAliasName(aliasName);
            case PLACE        -> placeRepository.findPhotoUrlByAliasName(aliasName);
            case EVENT        -> eventRepository.findPhotoUrlByAliasName(aliasName);
            case SERVICE_PROVIDER -> serviceProviderRepository.findPhotoUrlByAliasName(aliasName);
        };
    }

    /**
     * Batch-resolves photo URLs for multiple alias names, grouped by type.
     * Replaces N individual queries with at most 3 queries (one per type).
     *
     * @param entries map of aliasName → AliasType
     * @return map of aliasName → photoUrl (only entries with non-null photos)
     */
    public Map<String, String> resolveAll(Map<String, AliasType> entries) {
        if (entries == null || entries.isEmpty()) return Map.of();

        // Group by type
        Map<AliasType, Set<String>> byType = entries.entrySet().stream()
                .collect(Collectors.groupingBy(Map.Entry::getValue,
                        Collectors.mapping(Map.Entry::getKey, Collectors.toSet())));

        Map<String, String> result = new HashMap<>();

        Set<String> personAliases = byType.getOrDefault(AliasType.PERSON, Set.of());
        if (!personAliases.isEmpty()) {
            result.putAll(personRepository.findPhotoUrlsByAliasNameIn(personAliases));
        }

        Set<String> placeAliases = byType.getOrDefault(AliasType.PLACE, Set.of());
        if (!placeAliases.isEmpty()) {
            result.putAll(placeRepository.findPhotoUrlsByAliasNameIn(placeAliases));
        }

        Set<String> eventAliases = byType.getOrDefault(AliasType.EVENT, Set.of());
        if (!eventAliases.isEmpty()) {
            result.putAll(eventRepository.findPhotoUrlsByAliasNameIn(eventAliases));
        }

        Set<String> professionalAliases = byType.getOrDefault(AliasType.SERVICE_PROVIDER, Set.of());
        for (String aliasName : professionalAliases) {
            serviceProviderRepository.findPhotoUrlByAliasName(aliasName)
                    .ifPresent(url -> result.put(aliasName, url));
        }

        return result;
    }
}
