package com.whereslist.api.country.application.usecase;

import com.whereslist.api.country.application.dto.CountryResponseDTO;
import com.whereslist.api.country.domain.entity.Country;
import com.whereslist.api.country.domain.repository.CountryRepository;
import com.whereslist.api.country.infrastructure.mapper.CountryMapper;
import com.whereslist.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class FindCountryByIdUseCase {
    private final CountryRepository countryRepository;

    public FindCountryByIdUseCase(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    public Country execute(Long id) {
        return countryRepository.findById(id).orElseThrow(() -> new RecordNotFoundException(id));
    }

    public CountryResponseDTO executeAsDTO(Long id) {
        return CountryMapper.toDTO(execute(id));
    }

}
