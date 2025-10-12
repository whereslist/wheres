package com.wheres.api.region.domain.repository;

import com.wheres.api.region.domain.entity.Region;

import java.util.List;
import java.util.Optional;

public interface RegionRepository {

    List<Region> listByCountryCodeAndLanguageCode(String countryCode, String languageCode);

    Optional<Region> findByRegionCodeAndCountryCode(String regionCode, String countryCode);
}
