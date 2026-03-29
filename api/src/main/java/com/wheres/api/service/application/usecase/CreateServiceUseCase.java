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
import com.wheres.api.service.application.dto.CreateServiceRequestDTO;
import com.wheres.api.shared.feature.domain.entity.AvailabilityRule;
import com.wheres.api.shared.feature.domain.entity.ContactInfo;
import com.wheres.api.shared.feature.infrastructure.mapper.AvailabilityMapper;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.event.ServiceSavedEvent;
import com.wheres.api.service.domain.model.ServicePriceUnit;
import com.wheres.api.service.domain.model.ServiceStatus;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;

import java.util.UUID;

@org.springframework.stereotype.Service
public class CreateServiceUseCase {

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

    public CreateServiceUseCase(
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

    public Service execute(CreateServiceRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Service payload is required");
        }

        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Alias ownerAlias = resolveOwnerAlias(dto.ownerAliasName(), accountId);

        UUID serviceId = UUID.randomUUID();
        String slug = generateSlug(dto.title(), serviceId.toString().substring(0, 6));

        java.math.BigDecimal price = dto.price() != null ? dto.price().price() : null;
        String currency = dto.price() != null && dto.price().currency() != null
                ? dto.price().currency().getCurrencyCode() : "USD";

        boolean placeReferenceProvided = dto.placeId() != null
                || (dto.placeAliasName() != null && !dto.placeAliasName().isBlank());

        Place place = null;
        if (dto.placeId() != null) {
            place = placeRepository.findById(dto.placeId()).orElse(null);
        } else if (dto.placeAliasName() != null && !dto.placeAliasName().isBlank()) {
            place = placeRepository.findByAliasName(dto.placeAliasName()).orElse(null);
        }
        if (placeReferenceProvided && place == null) {
            throw new IllegalArgumentException("Selected place was not found");
        }

        Address address = null;
        if (place == null && dto.address() != null) {
            address = findOrCreateAddressUseCase.execute(dto.address());
        }
        if (place == null && address == null) {
            throw new IllegalArgumentException("Location is required: select a place or provide an address with coordinates");
        }
        if (place != null && (place.getEffectiveAddress() == null
                || place.getEffectiveAddress().getLatitude() == null
                || place.getEffectiveAddress().getLongitude() == null)) {
            throw new IllegalArgumentException("Selected place does not have valid coordinates");
        }

        Category category = null;
        if (dto.categoryId() != null) {
            category = categoryRepository.findById(dto.categoryId()).orElse(null);
        }

        Service service = new Service(
                serviceId,
                slug,
                accountId,
                ownerAlias,
                dto.title(),
                dto.description(),
                dto.additionalInfo(),
                price,
                currency,
                dto.priceUnit() != null ? dto.priceUnit() : ServicePriceUnit.HOURLY,
                ServiceStatus.ACTIVE,
                dto.mode(),
                place,
                address,
                dto.contactInfo() != null
                        ? new ContactInfo(dto.contactInfo().phones(), dto.contactInfo().emails())
                        : new ContactInfo(),
                dto.showProvider(),
                dto.listedOnProfile(),
                dto.photoUrls(),
                null,
                null,
                dto.sessionDurationMinutes(),
                dto.negotiable() != null && dto.negotiable(),
                dto.availabilityNote(),
                dto.availabilityRules() != null ? availabilityMapper.ruleDtosToDomain(dto.availabilityRules()) : null,
                null,
                category,
                null
        );

        Service saved = serviceRepository.save(service);
        eventPublisher.publishEvent(new ServiceSavedEvent(saved));
        return saved;
    }

    private Alias resolveOwnerAlias(String requestedAliasName, UUID accountId) {
        if (requestedAliasName == null || requestedAliasName.isBlank()) {
            return personRepository.findByAccountId(accountId)
                    .map(Person::getAlias)
                    .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId));
        }

        Alias alias = aliasRepository.findByAliasName(requestedAliasName)
                .orElseThrow(() -> new RecordNotFoundException("alias " + requestedAliasName));

        switch (alias.getAliasType()) {
            case PERSON -> {
                Person person = personRepository.findByAccountId(accountId)
                        .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId));
                if (!person.getAliasName().equals(requestedAliasName)) {
                    throw new IllegalArgumentException("Cannot publish as another person's profile");
                }
            }
            case PLACE -> {
                Place place = placeRepository.findByAliasName(requestedAliasName)
                        .orElseThrow(() -> new RecordNotFoundException("place " + requestedAliasName));
                if (!place.getPlaceOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this place");
                }
            }
            case EVENT -> throw new IllegalArgumentException("Services cannot be published under an event alias");
            case SERVICE_PROVIDER -> {
                var profProfile = serviceProviderRepository.findByAliasName(requestedAliasName)
                        .orElseThrow(() -> new RecordNotFoundException("service provider profile " + requestedAliasName));
                if (!profProfile.getOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this professional profile");
                }
            }
            case COMMUNITY -> {
                var community = communityRepository.findByAliasName(requestedAliasName)
                        .orElseThrow(() -> new RecordNotFoundException("community " + requestedAliasName));
                if (!community.getOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this community");
                }
            }
        }
        return alias;
    }

    private String generateSlug(String title, String suffix) {
        String base = title.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
        if (base.isEmpty()) base = "service";
        return base + "-" + suffix;
    }
}
