package com.wheres.api.place.application.usecase;

import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.address.application.usecase.CreateAddressUseCase;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.application.usecase.CreateAliasUseCase;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.category.application.usecase.FindCategoryByIdUseCase;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.openingHour.application.usecase.CreateOpeningHourUseCase;
import com.wheres.api.openingHour.infrastructure.mapper.OpeningHourMapper;
import com.wheres.api.place.application.dto.PlaceCreateRequestDTO;
import com.wheres.api.place.domain.repository.PlaceRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class CreatePlaceUseCase {
    private final PlaceRepository placeRepository;
    private final CreateAliasUseCase createAliasUseCase;
    private final CreateAddressUseCase createAddressUseCase;
    private final FindCategoryByIdUseCase findCategoryByIdUseCase;
    private final CreateOpeningHourUseCase createOpeningHourUseCase;
    private final AccountRepository accountRepository;

    public CreatePlaceUseCase(PlaceRepository placeRepository,
                              CreateAliasUseCase createAliasUseCase,
                              CreateAddressUseCase createAddressUseCase,
                              FindCategoryByIdUseCase findCategoryByIdUseCase,
                              CreateOpeningHourUseCase createOpeningHourUseCase,
                              AccountRepository accountRepository) {
        this.placeRepository = placeRepository;
        this.createAliasUseCase = createAliasUseCase;
        this.createAddressUseCase = createAddressUseCase;
        this.findCategoryByIdUseCase = findCategoryByIdUseCase;
        this.createOpeningHourUseCase = createOpeningHourUseCase;
        this.accountRepository = accountRepository;
    }

    public void execute(PlaceCreateRequestDTO placeCreateRequestDTO) {

        Alias alias = createAliasUseCase.execute(placeCreateRequestDTO.placeAlias(), AliasType.PLACE.getValue());
        Address address = createAddressUseCase.execute(placeCreateRequestDTO.address());
        Category category = findCategoryByIdUseCase.execute(placeCreateRequestDTO.categoryId());
        var openingHours = placeCreateRequestDTO.openingHours() != null ?
                placeCreateRequestDTO.openingHours()
                        .stream()
                        .map(op -> createOpeningHourUseCase.execute(OpeningHourMapper.toDomain(op)))
                        .toList()
                : null;
        //placeRepository.save();
    }
}
