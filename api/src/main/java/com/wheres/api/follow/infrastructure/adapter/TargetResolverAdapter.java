package com.wheres.api.follow.infrastructure.adapter;

import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.port.TargetResolverPort;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TargetResolverAdapter implements TargetResolverPort {

    private final PersonRepository personRepository;
    private final PlaceRepository placeRepository;
    private final EventRepository eventRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final CommunityRepository communityRepository;

    public TargetResolverAdapter(PersonRepository personRepository,
                                 PlaceRepository placeRepository,
                                 EventRepository eventRepository,
                                 ServiceProviderRepository serviceProviderRepository,
                                 CommunityRepository communityRepository) {
        this.personRepository = personRepository;
        this.placeRepository = placeRepository;
        this.eventRepository = eventRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.communityRepository = communityRepository;
    }

    @Override
    public UUID resolveId(TargetType type, String aliasName) {
        return switch (type) {
            case PERSON -> personRepository.findIdByAliasName(aliasName)
                    .orElseThrow(() -> new RecordNotFoundException("Person not found"));
            case PLACE -> placeRepository.findIdByAliasName(aliasName)
                    .orElseThrow(() -> new RecordNotFoundException("Place not found"));
            case EVENT -> eventRepository.findIdByAliasName(aliasName)
                    .orElseThrow(() -> new RecordNotFoundException("Event not found"));
            case SERVICE_PROVIDER -> serviceProviderRepository.findByAliasName(aliasName)
                    .map(p -> p.getId())
                    .orElseThrow(() -> new RecordNotFoundException("ServiceProvider not found"));
            case COMMUNITY -> communityRepository.findByAliasName(aliasName)
                    .map(c -> c.getId())
                    .orElseThrow(() -> new RecordNotFoundException("Community not found"));
        };
    }
}
