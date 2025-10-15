package com.wheres.api.place.application.usecase;

import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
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
import com.wheres.api.shared.feature.domain.entity.PhoneNumber;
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

    public CreatePlaceUseCase(
            PlaceRepository placeRepository,
            FindCategoryByIdUseCase findCategoryByIdUseCase,
            FindOrCreateAddressUseCase findOrCreateAddressUseCase,
            CheckAliasAvailabilityUseCase checkAliasAvailabilityUseCase,
            ApplicationEventPublisher eventPublisher,
            AliasGenerator aliasGenerator) {
        this.placeRepository = placeRepository;
        this.findCategoryByIdUseCase = findCategoryByIdUseCase;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
        this.checkAliasAvailabilityUseCase = checkAliasAvailabilityUseCase;
        this.eventPublisher = eventPublisher;
        this.aliasGenerator = aliasGenerator;
    }

    @Transactional
    public Place execute(NewPlaceDTO dto) {

        String aliasName;
        do {
            aliasName = aliasGenerator.generateFromName(dto.name(), "place");
        } while (!checkAliasAvailabilityUseCase.execute(aliasName));

        var alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.PLACE)
                .build();

        var category = findCategoryByIdUseCase.execute(dto.categoryId());

        var profile = Profile.builder()
                .name(dto.name())
                .description(dto.description())
                .build();

        var address = findOrCreateAddressUseCase.execute(dto.address());

        var newPlace = Place.builder()
                .profile(profile)
                .alias(alias)
                .category(category)
                .address(address)
                .build();

        if (dto.phoneNumber() != null) {
            var phoneNumber = PhoneNumber.builder()
                    .countryCode(dto.phoneNumber().countryCode())
                    .number(dto.phoneNumber().number())
                    .build();
            newPlace.setPhoneNumber(phoneNumber);
        }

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

        eventPublisher.publishEvent(new PlaceSavedEvent(newPlace));
        return placeRepository.save(newPlace);
    }
}