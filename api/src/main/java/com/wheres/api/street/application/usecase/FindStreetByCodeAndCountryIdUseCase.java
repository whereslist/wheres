package com.wheres.api.street.application.usecase;

import com.wheres.api.street.domain.entity.Street;
import com.wheres.api.street.domain.repository.StreetRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Optional;
import java.util.UUID;

@Service
@Validated
public class FindStreetByCodeAndCountryIdUseCase {
    private final StreetRepository streetRepository;

    public FindStreetByCodeAndCountryIdUseCase(StreetRepository streetRepository) {
        this.streetRepository = streetRepository;
    }

    public Optional<Street> execute(String code, UUID countryId) {
        return streetRepository.findByCodeAndCountryId(code, countryId);
    }
}
