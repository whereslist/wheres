package com.wheres.api.place.application.usecase;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.event.AccountUpdatedEvent;
import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.account.domain.model.Role;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.application.usecase.CheckAliasAvailabilityUseCase;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.alias.domain.service.AliasGenerator;
import com.wheres.api.category.application.usecase.FindCategoryByIdUseCase;
import com.wheres.api.place.application.dto.NewPlaceDTO;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.event.PlaceSavedEvent;
import com.wheres.api.place.domain.model.PlaceFilter;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.placeOwner.domain.entity.PlaceOwner;
import com.wheres.api.placeOwner.domain.repository.PlaceOwnerRepository;
import com.wheres.api.shared.feature.domain.entity.Profile;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreatePlaceUseCase {

    private final PlaceRepository placeRepository;
    private final FindCategoryByIdUseCase findCategoryByIdUseCase;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;
    private final CheckAliasAvailabilityUseCase checkAliasAvailabilityUseCase;
    private final ApplicationEventPublisher eventPublisher;
    private final AliasGenerator aliasGenerator;
    private final AccountGateway accountGateway;
    private final AccountRepository accountRepository;
    private final PlaceOwnerRepository placeOwnerRepository;

    public CreatePlaceUseCase(
            PlaceRepository placeRepository,
            FindCategoryByIdUseCase findCategoryByIdUseCase,
            FindOrCreateAddressUseCase findOrCreateAddressUseCase,
            CheckAliasAvailabilityUseCase checkAliasAvailabilityUseCase,
            ApplicationEventPublisher eventPublisher,
            AliasGenerator aliasGenerator,
            AccountGateway accountGateway,
            AccountRepository accountRepository,
            PlaceOwnerRepository placeOwnerRepository) {
        this.placeRepository = placeRepository;
        this.findCategoryByIdUseCase = findCategoryByIdUseCase;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
        this.checkAliasAvailabilityUseCase = checkAliasAvailabilityUseCase;
        this.eventPublisher = eventPublisher;
        this.aliasGenerator = aliasGenerator;
        this.accountGateway = accountGateway;
        this.accountRepository = accountRepository;
        this.placeOwnerRepository = placeOwnerRepository;
    }

    @Transactional
    public Place execute(NewPlaceDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Place payload is required");
        }

        // Get the current authenticated user
        Account account = accountGateway.getSessionAccount()
                .orElseThrow(() -> new IllegalStateException("User must be authenticated to create a place"));

        String aliasName;
        do {
            aliasName = aliasGenerator.generateFromName(dto.name(), "place");
        } while (!checkAliasAvailabilityUseCase.execute(aliasName));

        var alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.PLACE)
                .build();

        var category = findCategoryByIdUseCase.execute(dto.category().id());

        var profile = Profile.builder()
                .name(dto.name())
                .description(dto.description())
                .build();

        // Find or create PlaceOwner for this account
        PlaceOwner placeOwner = placeOwnerRepository.findByAccountId(account.getId())
                .orElseGet(() -> {
                    PlaceOwner newOwner = PlaceOwner.builder()
                            .account(account)
                            .build();
                    return placeOwnerRepository.save(newOwner);
                });

        // Find parent place if specified
        Place parentPlace = null;
        if (dto.parentPlaceAliasName() != null && !dto.parentPlaceAliasName().isBlank()) {
            parentPlace = placeRepository.findByAliasName(dto.parentPlaceAliasName())
                    .orElseThrow(() -> new IllegalArgumentException("Parent place not found: " + dto.parentPlaceAliasName()));
        }

        // Create address if provided. Otherwise, use parent's effective address (if available).
        Address address = dto.address() != null ? findOrCreateAddressUseCase.execute(dto.address()) : null;
        Address effectiveAddress = address != null
                ? address
                : (parentPlace != null ? parentPlace.getEffectiveAddress() : null);
        if (!hasValidCoordinates(effectiveAddress)) {
            throw new IllegalArgumentException("Location is required: provide an address with coordinates or choose a parent place with a valid location");
        }

        var newPlace = Place.builder()
                .profile(profile)
                .alias(alias)
                .category(category)
                .address(address)
                .placeOwner(placeOwner)
                .parentPlace(parentPlace)
                .build();

        if (dto.placeFilter() != null) {
            var placeFilter = PlaceFilter.builder()
                    .isCommercial(dto.placeFilter().isCommercial())
                    .isMobile(dto.placeFilter().isMobile())
                    .isNature(dto.placeFilter().isNature())
                    .isResidence(dto.placeFilter().isResidence())
                    .isPublicSpace(dto.placeFilter().isPublicSpace())
                    .build();
            newPlace.setPlaceFilter(placeFilter);
        }

        // Assign PLACE_OWNER role to the user if they don't have it yet
        if (!account.getRoles().contains(Role.ROLE_PLACE_OWNER)) {
            account.addRole(Role.ROLE_PLACE_OWNER);
            Account savedAccount = accountRepository.save(account);
            // Publish event to refresh all user sessions with updated roles
            eventPublisher.publishEvent(new AccountUpdatedEvent(savedAccount));
        }

        Place savedPlace = placeRepository.save(newPlace);
        eventPublisher.publishEvent(new PlaceSavedEvent(savedPlace));
        return savedPlace;
    }

    private boolean hasValidCoordinates(Address address) {
        return address != null && address.getLatitude() != null && address.getLongitude() != null;
    }
}
