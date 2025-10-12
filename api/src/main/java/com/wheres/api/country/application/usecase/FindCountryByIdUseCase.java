package com.wheres.api.country.application.usecase;

import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.country.domain.repository.CountryRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Service
@Validated
public class FindCountryByIdUseCase {
    private final CountryRepository countryRepository;

    public FindCountryByIdUseCase(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    public Country execute(UUID countryId) {
        return countryRepository.findById(countryId).orElseThrow(() -> new RecordNotFoundException(countryId));
    }
}
