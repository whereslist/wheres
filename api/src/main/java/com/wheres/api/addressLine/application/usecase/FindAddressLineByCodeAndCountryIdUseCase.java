package com.wheres.api.addressLine.application.usecase;

import com.wheres.api.addressLine.domain.entity.AddressLine;
import com.wheres.api.addressLine.domain.repository.AddressLineRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;

@Service
@Validated
public class FindAddressLineByCodeAndCountryIdUseCase {
    private final AddressLineRepository addressLineRepository;

    public FindAddressLineByCodeAndCountryIdUseCase(AddressLineRepository addressLineRepository) {
        this.addressLineRepository = addressLineRepository;
    }

    public Optional<AddressLine> execute(String code, Long countryId) {
        return addressLineRepository.findByCodeAndCountryId(code, countryId);
    }
}
