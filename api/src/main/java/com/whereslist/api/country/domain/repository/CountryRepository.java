package com.whereslist.api.country.domain.repository;

import com.whereslist.api.country.domain.entity.Country;

import java.util.List;
import java.util.Optional;

public interface CountryRepository {

    List<Country> list();

    List<Country> listByLanguageCode(String languageCode);

    Optional<Country> findById(Long id);
}
