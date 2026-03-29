package com.wheres.api.product.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.repository.AliasRepository;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.product.application.dto.UpdateProductRequestDTO;
import com.wheres.api.shared.feature.domain.entity.ContactInfo;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.event.ProductSavedEvent;
import com.wheres.api.product.domain.repository.ProductRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class UpdateProductUseCase {

    private final ProductRepository productRepository;
    private final AccountGateway accountGateway;
    private final ApplicationEventPublisher eventPublisher;
    private final PlaceRepository placeRepository;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;
    private final PersonRepository personRepository;
    private final AliasRepository aliasRepository;
    private final EventRepository eventRepository;
    private final CommunityRepository communityRepository;

    public UpdateProductUseCase(ProductRepository productRepository,
                                AccountGateway accountGateway,
                                ApplicationEventPublisher eventPublisher,
                                PlaceRepository placeRepository,
                                FindOrCreateAddressUseCase findOrCreateAddressUseCase,
                                PersonRepository personRepository,
                                AliasRepository aliasRepository,
                                EventRepository eventRepository,
                                CommunityRepository communityRepository) {
        this.productRepository = productRepository;
        this.accountGateway = accountGateway;
        this.eventPublisher = eventPublisher;
        this.placeRepository = placeRepository;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
        this.personRepository = personRepository;
        this.aliasRepository = aliasRepository;
        this.eventRepository = eventRepository;
        this.communityRepository = communityRepository;
    }

    public Product execute(String slug, UpdateProductRequestDTO dto) {
        UUID accountId = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated"))
                .getId();

        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new RecordNotFoundException(slug));

        if (!product.getOwnerAccountId().equals(accountId)) {
            throw new IllegalStateException("Not authorized to update this product");
        }

        if (dto.title() != null && !dto.title().isBlank()) product.setTitle(dto.title());
        if (dto.description() != null) product.setDescription(dto.description());
        if (dto.additionalInfo() != null) product.setAdditionalInfo(dto.additionalInfo());
        if (dto.price() != null) {
            product.setPrice(dto.price().price());
            if (dto.price().currency() != null) product.setCurrency(dto.price().currency().getCurrencyCode());
        }
        if (dto.type() != null) product.setProductType(dto.type());
        if (dto.priceUnit() != null) product.setPriceUnit(dto.priceUnit());
        if (dto.condition() != null) product.setCondition(dto.condition());

        if (dto.ownerAliasName() != null) {
            Alias newAlias = dto.ownerAliasName().isBlank()
                    ? personRepository.findByAccountId(accountId)
                            .map(Person::getAlias)
                            .orElseThrow(() -> new RecordNotFoundException("person for account " + accountId))
                    : resolveAndValidateAlias(dto.ownerAliasName(), accountId);
            product.setOwnerAlias(newAlias);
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
            product.setPlace(place);
            product.setAddress(null);
        } else if (dto.address() != null) {
            Address addr = findOrCreateAddressUseCase.execute(dto.address());
            product.setAddress(addr);
            product.setPlace(null);
        }

        if (dto.contactInfo() != null) {
            product.setContactInfo(new ContactInfo(dto.contactInfo().phones(), dto.contactInfo().emails()));
        }
        if (dto.showSeller() != null) product.setShowSeller(dto.showSeller());
        if (dto.listedOnProfile() != null) product.setListedOnProfile(dto.listedOnProfile());
        if (dto.photoUrls() != null) product.setPhotoUrls(dto.photoUrls());
        if (dto.negotiable() != null) product.setNegotiable(dto.negotiable());
        if (dto.deliveryType() != null) product.setDeliveryType(dto.deliveryType());
        if (dto.category() != null) product.setCategory(dto.category());
        if (dto.bedrooms() != null) product.setBedrooms(dto.bedrooms());
        if (dto.areaM2() != null) product.setAreaM2(dto.areaM2());
        if (dto.vehicleYear() != null) product.setVehicleYear(dto.vehicleYear());
        if (dto.mileageKm() != null) product.setMileageKm(dto.mileageKm());
        if (dto.bathrooms() != null) product.setBathrooms(dto.bathrooms());
        if (dto.petFriendly() != null) product.setPetFriendly(dto.petFriendly());
        if (dto.furnished() != null) product.setFurnished(dto.furnished());
        if (dto.parkingSpots() != null) product.setParkingSpots(dto.parkingSpots());
        product.setUpdatedAt(Instant.now());

        Product saved = productRepository.save(product);
        eventPublisher.publishEvent(new ProductSavedEvent(saved));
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
            case EVENT -> {
                var event = eventRepository.findByAliasName(aliasName)
                        .orElseThrow(() -> new RecordNotFoundException("event " + aliasName));
                if (!event.getOwnerAccountId().equals(accountId)) {
                    throw new IllegalArgumentException("Not authorized to publish as this event");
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
