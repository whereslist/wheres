package com.wheres.api.region.domain.repository;

import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.region.domain.entity.Region;

import java.util.List;
import java.util.Optional;

public interface RegionRepository {

    List<Region> listByCountryCodeAndLanguageCode(String countryCode, String languageCode);

    Optional<Region> findByRegionCodeAndCountry(String regionCode, Country country);
}
