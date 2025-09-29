package com.wheres.api.country.application.usecase;

import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.country.domain.repository.CountryRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindCountryByCountryCodeUseCase {
    private final CountryRepository countryRepository;

    public FindCountryByCountryCodeUseCase(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    public Country execute(String countryCode) {
        return countryRepository.findByCountryCode(countryCode).orElseThrow(() -> new RecordNotFoundException(countryCode));
    }

}
