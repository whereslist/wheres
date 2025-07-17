package com.whereslist.api.place.application.usecase;

import com.whereslist.api.account.boundary.AccountService;
import com.whereslist.api.address.application.usecase.CreateAddressUseCase;
import com.whereslist.api.address.domain.entity.Address;
import com.whereslist.api.alias.application.usecase.CreateAliasUseCase;
import com.whereslist.api.alias.domain.entity.Alias;
import com.whereslist.api.alias.infrastructure.persistence.AliasType;
import com.whereslist.api.category.application.usecase.FindCategoryByIdUseCase;
import com.whereslist.api.category.domain.entity.Category;
import com.whereslist.api.openingHour.application.usecase.CreateOpeningHourUseCase;
import com.whereslist.api.openingHour.infrastructure.mapper.OpeningHourMapper;
import com.whereslist.api.place.application.dto.PlaceCreateRequestDTO;
import com.whereslist.api.place.domain.repository.PlaceRepository;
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
    private final AccountService accountService;

    public CreatePlaceUseCase(PlaceRepository placeRepository,
                              CreateAliasUseCase createAliasUseCase,
                              CreateAddressUseCase createAddressUseCase,
                              FindCategoryByIdUseCase findCategoryByIdUseCase,
                              CreateOpeningHourUseCase createOpeningHourUseCase,
                              AccountService accountService) {
        this.placeRepository = placeRepository;
        this.createAliasUseCase = createAliasUseCase;
        this.createAddressUseCase = createAddressUseCase;
        this.findCategoryByIdUseCase = findCategoryByIdUseCase;
        this.createOpeningHourUseCase = createOpeningHourUseCase;
        this.accountService = accountService;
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
