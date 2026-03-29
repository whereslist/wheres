package com.wheres.api.service.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.category.domain.repository.CategoryRepository;
import com.wheres.api.service.application.dto.UpdateServiceRequestDTO;
import com.wheres.api.shared.feature.domain.entity.ContactInfo;
import com.wheres.api.shared.feature.infrastructure.mapper.AvailabilityMapper;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.event.ServiceSavedEvent;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.UUID;

@org.springframework.stereotype.Service
public class UpdateServiceUseCase {

    private final ServiceRepository serviceRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;
    private final PlaceRepository placeRepository;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;
    private final PersonRepository personRepository;
    private final AliasRepository aliasRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final CommunityRepository communityRepository;
    private final CategoryRepository categoryRepository;
    private final AvailabilityMapper availabilityMapper;

    public UpdateServiceUseCase(
            ServiceRepository serviceRepository,
            AccountGateway accountGateway,
            ApplicationEventPublisher eventPublisher,
            PlaceRepository placeRepository,
            FindOrCreateAddressUseCase findOrCreateAddressUseCase,
            PersonRepository personRepository,
            AliasRepository aliasRepository,
            ServiceProviderRepository serviceProviderRepository,
            CommunityRepository communityRepository,
            CategoryRepository categoryRepository,
            AvailabilityMapper availabilityMapper) {
        this.serviceRepository = serviceRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
        this.placeRepository = placeRepository;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
        this.personRepository = personRepository;
        this.aliasRepository = aliasRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.communityRepository = communityRepository;
        this.categoryRepository = categoryRepository;
        this.availabilityMapper = availabilityMapper;
    }

    public Service execute(String slug, UpdateServiceRequestDTO dto) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Service service = serviceRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!service.getOwnerAccountId().equals(accountId)) {
            throw new IllegalStateException("Not authorized to update this service");
        }

        if (dto.title() != null && !dto.title().isBlank()) service.setTitle(dto.title());
        if (dto.description() != null) service.setDescription(dto.description());
        if (dto.additionalInfo() != null) service.setAdditionalInfo(dto.additionalInfo());
        if (dto.price() != null) {
            service.setPrice(dto.price().price());
            if (dto.price().currency() != null) service.setCurrency(dto.price().currency().getCurrencyCode());
        }
        if (dto.priceUnit() != null) service.setPriceUnit(dto.priceUnit());
        if (dto.mode() != null) service.setMode(dto.mode());
        if (dto.status() != null) service.setStatus(dto.status());
        if (dto.sessionDurationMinutes() != null) service.setSessionDurationMinutes(dto.sessionDurationMinutes());
        if (dto.negotiable() != null) service.setNegotiable(dto.negotiable());
        if (dto.availabilityNote() != null) service.setAvailabilityNote(dto.availabilityNote());
        if (dto.availabilityRules() != null) service.setAvailabilityRules(availabilityMapper.ruleDtosToDomain(dto.availabilityRules()));
        service.setUpdatedAt(Instant.now());

        if (dto.ownerAliasName() != null) {
            Alias newAlias = dto.ownerAliasName().isBlank()
                    ? personRepository.findByAccountId(accountId)
                            .map(Person::getAlias)
                            .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId))
                    : resolveAndValidateAlias(dto.ownerAliasName(), accountId);
            service.setOwnerAlias(newAlias);
        }

        if (dto.placeId() != null || (dto.placeAliasName() != null && !dto.placeAliasName().isBlank())) {
            Place place = dto.placeId() != null
                    ? placeRepository.findById(dto.placeId()).orElse(null)
                    : placeRepository.findByAliasName(dto.placeAliasName()).orElse(null);
            if (place == null) {
                throw new IllegalArgumentException("Selected place was not found");
            }
            if (place.getEffectiveAddress() == null
                    || place.getEffectiveAddress().getLatitude() == null
                    || place.getEffectiveAddress().getLongitude() == null) {
                throw new IllegalArgumentException("Selected place does not have valid coordinates");
            }
            service.setPlace(place);
            service.setAddress(null);
        } else if (dto.address() != null) {
            Address addr = findOrCreateAddressUseCase.execute(dto.address());
            service.setAddress(addr);
            service.setPlace(null);
        }

        if (dto.contactInfo() != null) {
            service.setContactInfo(new ContactInfo(dto.contactInfo().phones(), dto.contactInfo().emails()));
        }
        if (dto.showProvider() != null) service.setShowProvider(dto.showProvider());
        if (dto.listedOnProfile() != null) service.setListedOnProfile(dto.listedOnProfile());
        if (dto.photoUrls() != null) service.setPhotoUrls(dto.photoUrls());
        if (dto.categoryId() != null) {
            Category category = categoryRepository.findById(dto.categoryId()).orElse(null);
            service.setCategory(category);
        }

        Service saved = serviceRepository.save(service);
        eventPublisher.publishEvent(new ServiceSavedEvent(saved));
        return saved;
    }

    private Alias resolveAndValidateAlias(String aliasName, UUID accountId) {
        Alias alias = aliasRepository.findByAliasName(aliasName)
                .orElseThrow(() -> new RecordNotFoundException("alias " + aliasName));

        switch (alias.getAliasType()) {
            case PERSON -> {
                Person person = personRepository.findByAccountId(accountId)
                        .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId));
                if (!person.getAliasName().equals(aliasName)) {
                    throw new IllegalArgumentException("Cannot publish as another person's profile");
                }
            }
            case PLACE -> {
                Place place = placeRepository.findByAliasName(aliasName)
                        .orElseThrow(() -> new RecordNotFoundException("place " + aliasName));
                if (!place.getPlaceOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this place");
                }
            }
            case EVENT -> throw new IllegalArgumentException("Services cannot be published under an event alias");
            case SERVICE_PROVIDER -> {
                var profProfile = serviceProviderRepository.findByAliasName(aliasName)
                        .orElseThrow(() -> new RecordNotFoundException("service provider profile " + aliasName));
                if (!profProfile.getOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this professional profile");
                }
            }
            case COMMUNITY -> {
                var community = communityRepository.findByAliasName(aliasName)
                        .orElseThrow(() -> new RecordNotFoundException("community " + aliasName));
                if (!community.getOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this community");
                }
            }
        }
        return alias;
    }
}
