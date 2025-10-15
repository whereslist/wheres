package com.wheres.api.street.application.usecase;

import com.wheres.api.locality.application.usecase.FindLocalityByIdUseCase;
import com.wheres.api.postalCode.application.usecase.FindPostalCodeByCodeAndCountryIdOrSaveUseCase;
import com.wheres.api.street.application.dto.StreetDTO;
import com.wheres.api.street.domain.entity.Street;
import com.wheres.api.street.domain.repository.StreetRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindOrCreateStreetUseCase {
    private final StreetRepository streetRepository;
    private final FindPostalCodeByCodeAndCountryIdOrSaveUseCase findPostalCodeByCodeAndCountryIdOrSaveUseCase;
    private final FindLocalityByIdUseCase findLocalityByIdUseCase;

    public FindOrCreateStreetUseCase(StreetRepository streetRepository,
                                     FindPostalCodeByCodeAndCountryIdOrSaveUseCase findPostalCodeByCodeAndCountryIdOrSaveUseCase,
                                     FindLocalityByIdUseCase findLocalityByIdUseCase) {
        this.streetRepository = streetRepository;
        this.findPostalCodeByCodeAndCountryIdOrSaveUseCase = findPostalCodeByCodeAndCountryIdOrSaveUseCase;
        this.findLocalityByIdUseCase = findLocalityByIdUseCase;
    }

    @Transactional
    public Street execute(StreetDTO dto) {

        var street = streetRepository.findByCodeAndCountryId(dto.postalCode().code(), dto.postalCode().countryId());
        if (street.isPresent()) {
            return street.get();
        }
        var locality = findLocalityByIdUseCase.execute(dto.localityId());
        var postalCode = findPostalCodeByCodeAndCountryIdOrSaveUseCase.execute(dto.postalCode());
        var newStreet = Street.builder()
                .name(dto.name())
                .locality(locality)
                .postalCode(postalCode)
                .build();
        return streetRepository.findOrSave(newStreet);
    }

}
