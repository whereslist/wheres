package com.wheres.api.addressLine.application.usecase;

import com.wheres.api.addressLine.application.dto.AddressLineDTO;
import com.wheres.api.addressLine.domain.entity.AddressLine;
import com.wheres.api.addressLine.domain.repository.AddressLineRepository;
import com.wheres.api.district.application.usecase.FindDistrictByIdUseCase;
import com.wheres.api.postalCode.application.usecase.FindPostalCodeByCodeAndCountryIdOrSaveUseCase;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindOrCreateAddressLineUseCase {
    private final AddressLineRepository addressLineRepository;
    private final FindPostalCodeByCodeAndCountryIdOrSaveUseCase findPostalCodeByCodeAndCountryIdOrSaveUseCase;
    private final FindDistrictByIdUseCase findDistrictByIdUseCase;

    public FindOrCreateAddressLineUseCase(AddressLineRepository addressLineRepository,
                                          FindPostalCodeByCodeAndCountryIdOrSaveUseCase findPostalCodeByCodeAndCountryIdOrSaveUseCase,
                                          FindDistrictByIdUseCase findDistrictByIdUseCase) {
        this.addressLineRepository = addressLineRepository;
        this.findPostalCodeByCodeAndCountryIdOrSaveUseCase = findPostalCodeByCodeAndCountryIdOrSaveUseCase;
        this.findDistrictByIdUseCase = findDistrictByIdUseCase;
    }

    @Transactional
    public AddressLine execute(AddressLineDTO dto) {

        var addressLine = addressLineRepository.findByCodeAndCountryId(dto.postalCode().code(), dto.postalCode().countryId());
        if (addressLine.isPresent()) {
            return addressLine.get();
        }
        var district = findDistrictByIdUseCase.execute(dto.districtId());
        var postalCode = findPostalCodeByCodeAndCountryIdOrSaveUseCase.execute(dto.postalCode());
        var newAddressLine = AddressLine.builder()
                .name(dto.name())
                .district(district)
                .postalCode(postalCode)
                .build();
        return addressLineRepository.findOrSave(newAddressLine);
    }

}
