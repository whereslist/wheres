package com.wheres.api.street.application.usecase;

import com.wheres.api.street.application.dto.StreetDTO;
import com.wheres.api.street.domain.entity.Street;
import com.wheres.api.street.domain.repository.StreetRepository;
import com.wheres.api.district.application.usecase.FindDistrictByIdUseCase;
import com.wheres.api.postalCode.application.usecase.FindPostalCodeByCodeAndCountryIdOrSaveUseCase;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindOrCreateStreetUseCase {
    private final StreetRepository streetRepository;
    private final FindPostalCodeByCodeAndCountryIdOrSaveUseCase findPostalCodeByCodeAndCountryIdOrSaveUseCase;
    private final FindDistrictByIdUseCase findDistrictByIdUseCase;

    public FindOrCreateStreetUseCase(StreetRepository streetRepository,
                                     FindPostalCodeByCodeAndCountryIdOrSaveUseCase findPostalCodeByCodeAndCountryIdOrSaveUseCase,
                                     FindDistrictByIdUseCase findDistrictByIdUseCase) {
        this.streetRepository = streetRepository;
        this.findPostalCodeByCodeAndCountryIdOrSaveUseCase = findPostalCodeByCodeAndCountryIdOrSaveUseCase;
        this.findDistrictByIdUseCase = findDistrictByIdUseCase;
    }

    @Transactional
    public Street execute(StreetDTO dto) {

        var street = streetRepository.findByCodeAndCountryId(dto.postalCode().code(), dto.postalCode().countryId());
        if (street.isPresent()) {
            return street.get();
        }
        var district = findDistrictByIdUseCase.execute(dto.districtId());
        var postalCode = findPostalCodeByCodeAndCountryIdOrSaveUseCase.execute(dto.postalCode());
        var newStreet = Street.builder()
                .name(dto.name())
                .district(district)
                .postalCode(postalCode)
                .build();
        return streetRepository.findOrSave(newStreet);
    }

}
