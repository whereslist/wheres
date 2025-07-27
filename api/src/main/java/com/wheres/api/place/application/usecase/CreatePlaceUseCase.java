package com.wheres.api.place.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.model.Role;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.application.usecase.ValidateAliasUniquenessUseCase;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.authentication.application.usecase.RefreshUserDetailsInAllSessionsUseCase;
import com.wheres.api.category.application.usecase.FindCategoryByIdUseCase;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.openingHour.domain.entity.ClosedDay;
import com.wheres.api.openingHour.domain.entity.OpeningHour;
import com.wheres.api.place.application.dto.PlaceRequestDTO;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.event.PlaceSavedEvent;
import com.wheres.api.place.domain.model.PlaceFilter;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.placeOwner.application.usecase.FindPlaceOwnerByAccountUseCase;
import com.wheres.api.placeOwner.domain.entity.PlaceOwner;
import com.wheres.api.shared.feature.domain.entity.PhoneNumber;
import com.wheres.api.shared.feature.domain.entity.Profile;
import jakarta.transaction.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class CreatePlaceUseCase {

    private final PlaceRepository placeRepository;
    private final FindPlaceOwnerByAccountUseCase findPlaceOwnerByAccountUseCase;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase;
    private final FindCategoryByIdUseCase findCategoryByIdUseCase;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;
    private final AccountRepository accountRepository;
    private final RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsUseCase;
    private final ApplicationEventPublisher eventPublisher;

    public CreatePlaceUseCase(
            PlaceRepository placeRepository,
            FindPlaceOwnerByAccountUseCase findPlaceOwnerByAccountUseCase,
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase,
            FindCategoryByIdUseCase findCategoryByIdUseCase,
            FindOrCreateAddressUseCase findOrCreateAddressUseCase,
            AccountRepository accountRepository,
            RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsUseCase,
            ApplicationEventPublisher eventPublisher) {
        this.placeRepository = placeRepository;
        this.findPlaceOwnerByAccountUseCase = findPlaceOwnerByAccountUseCase;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.validateAliasUniquenessUseCase = validateAliasUniquenessUseCase;
        this.findCategoryByIdUseCase = findCategoryByIdUseCase;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
        this.accountRepository = accountRepository;
        this.refreshUserDetailsUseCase = refreshUserDetailsUseCase;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Place execute(PlaceRequestDTO dto) {

        if (!dto.agrees()) {
            return null;
        }
        validateAliasUniquenessUseCase.execute(dto.aliasName());

        Account currentUser = getCurrentAccountUseCase.execute();
        Category category = findCategoryByIdUseCase.execute(dto.categoryId());

        PlaceOwner placeOwner = findPlaceOwnerByAccountUseCase.execute(currentUser)
                .orElseGet(() -> {
                            currentUser.addRole(Role.ROLE_PLACE_OWNER);
                            accountRepository.save(currentUser);
                            refreshUserDetailsUseCase.execute(currentUser.getUsername());
                            return PlaceOwner.builder()
                                    .account(currentUser)
                                    .build();
                        }
                );

        Profile profile = Profile.builder()
                .name(dto.name())
                .description(dto.description())
                .build();

        Alias alias = Alias.builder()
                .aliasName(dto.aliasName())
                .aliasType(AliasType.PLACE)
                .build();

        Address address = findOrCreateAddressUseCase.execute(dto.address());

        Place newPlace = Place.builder()
                .profile(profile)
                .alias(alias)
                .category(category)
                .address(address)
                .placeOwner(placeOwner)
                .build();

        if (dto.phoneNumber() != null) {
            PhoneNumber phoneNumber = PhoneNumber.builder()
                    .countryCode(dto.phoneNumber().countryCode())
                    .number(dto.phoneNumber().number())
                    .build();
            newPlace.setPhoneNumber(phoneNumber);
        }

        if (dto.placeFilter() != null) {
            PlaceFilter placeFilter = PlaceFilter.builder()
                    .isCommercial(dto.placeFilter().isCommercial())
                    .isMobile(dto.placeFilter().isMobile())
                    .isNature(dto.placeFilter().isNature())
                    .isResidence(dto.placeFilter().isResidence())
                    .isPublicSpace(dto.placeFilter().isPublicSpace())
                    .build();
            newPlace.setPlaceFilter(placeFilter);
        }

        if (dto.openingHours() != null) {
            dto.openingHours().forEach(ohDto -> newPlace.addOpeningHour(
                    ohDto.dayOfWeek(),
                    OpeningHour.builder()
                            .dayOfWeek(ohDto.dayOfWeek())
                            .openingTime(ohDto.openingTime())
                            .closingTime(ohDto.closingTime())
                            .build())
            );
        }

        if (dto.closedDays() != null) {
            dto.closedDays().forEach(cd -> newPlace.addClosedDay(new ClosedDay(cd)));
        }
        eventPublisher.publishEvent(new PlaceSavedEvent(newPlace));
        return placeRepository.save(newPlace);
    }
}