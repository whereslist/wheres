package com.whereslist.api.country.infrastructure.persistence;

import com.whereslist.api.country.domain.entity.Country;
import com.whereslist.api.country.domain.repository.CountryRepository;
import com.whereslist.api.country.infrastructure.mapper.CountryMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaCountryRepository implements CountryRepository {
    private final SpringDataCountryRepository springDataCountryRepository;

    public JpaCountryRepository(SpringDataCountryRepository springDataCountryRepository) {
        this.springDataCountryRepository = springDataCountryRepository;
    }

    @Override
    public Optional<Country> findById(Long id) {
        return springDataCountryRepository
                .findById(id)
                .map(CountryMapper::toDomain);
    }

    @Override
    public List<Country> listByLanguageCode(String languageCode) {
        return springDataCountryRepository
                .findByLanguageCode(languageCode)
                .stream()
                .map(CountryMapper::toDomain)
                .toList();
    }

    @Override
    public List<Country> list() {
        return springDataCountryRepository
                .findAll()
                .stream()
                .map(CountryMapper::toDomain)
                .toList();
    }

}
