package com.wheres.api.country.infrastructure.persistence;

import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.country.domain.repository.CountryRepository;
import com.wheres.api.country.infrastructure.mapper.CountryMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaCountryRepository implements CountryRepository {
    private final SpringDataCountryRepository springDataCountryRepository;
    private final CountryMapper countryMapper;

    public JpaCountryRepository(SpringDataCountryRepository springDataCountryRepository, CountryMapper countryMapper) {
        this.springDataCountryRepository = springDataCountryRepository;
        this.countryMapper = countryMapper;
    }

    @Override
    public Optional<Country> findById(Long id) {
        return springDataCountryRepository
                .findById(id)
                .map(countryMapper::toDomain);
    }

    public Optional<Country> findByCountryCode(String countryCode) {
        return springDataCountryRepository
                .findByCountryCode(countryCode)
                .map(countryMapper::toDomain);
    }

    @Override
    public List<Country> listByLanguageCode(String languageCode) {
        return springDataCountryRepository
                .findByLanguageCode(languageCode)
                .stream()
                .map(countryMapper::toDomain)
                .toList();
    }

    @Override
    public List<Country> list() {
        return springDataCountryRepository
                .findAll()
                .stream()
                .map(countryMapper::toDomain)
                .toList();
    }

}
