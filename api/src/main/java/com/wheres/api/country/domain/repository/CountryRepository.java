package com.wheres.api.country.domain.repository;

import com.wheres.api.country.domain.entity.Country;

import java.util.List;
import java.util.Optional;

public interface CountryRepository {

    List<Country> list();

    List<Country> listByLanguageCode(String languageCode);

    Optional<Country> findById(Long id);

    Optional<Country> findByCountryCode(String countryCode);
}
