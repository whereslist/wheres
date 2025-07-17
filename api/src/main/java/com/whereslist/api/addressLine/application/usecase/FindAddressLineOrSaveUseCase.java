package com.whereslist.api.addressLine.application.usecase;

import com.whereslist.api.addressLine.application.dto.AddressLineRequestDTO;
import com.whereslist.api.addressLine.domain.entity.AddressLine;
import com.whereslist.api.addressLine.domain.repository.AddressLineRepository;
import com.whereslist.api.addressLine.infrastructure.mapper.AddressLineMapper;
import com.whereslist.api.district.application.usecase.FindDistrictByIdUseCase;
import com.whereslist.api.postalCode.application.usecase.FindPostalCodeByCodeAndCountryIdOrSaveUseCase;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindAddressLineOrSaveUseCase {
    private final AddressLineRepository addressLineRepository;
    private final FindPostalCodeByCodeAndCountryIdOrSaveUseCase findPostalCodeByCodeAndCountryIdOrSaveUseCase;
    private final FindDistrictByIdUseCase findDistrictByIdUseCase;

    public FindAddressLineOrSaveUseCase(AddressLineRepository addressLineRepository,
                                        FindPostalCodeByCodeAndCountryIdOrSaveUseCase findPostalCodeByCodeAndCountryIdOrSaveUseCase,
                                        FindDistrictByIdUseCase findDistrictByIdUseCase) {
        this.addressLineRepository = addressLineRepository;
        this.findPostalCodeByCodeAndCountryIdOrSaveUseCase = findPostalCodeByCodeAndCountryIdOrSaveUseCase;
        this.findDistrictByIdUseCase = findDistrictByIdUseCase;
    }

    public AddressLine execute(AddressLineRequestDTO dto) {

        var addressLine = addressLineRepository.findByCodeAndCountryId(dto.postalCodeRequestDTO().code(), dto.postalCodeRequestDTO().countryId());
        if (addressLine.isPresent()) {
            return addressLine.get();
        }
        var district = findDistrictByIdUseCase.execute(dto.districtId());
        var postalCode = findPostalCodeByCodeAndCountryIdOrSaveUseCase.execute(dto.postalCodeRequestDTO());
        var newAddressLine = AddressLine.builder()
                .name(dto.name())
                .district(district)
                .postalCode(postalCode)
                .build();
        return addressLineRepository.findOrSave(newAddressLine);
    }

}
