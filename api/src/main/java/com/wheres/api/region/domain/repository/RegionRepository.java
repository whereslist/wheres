package com.wheres.api.region.domain.repository;

import com.wheres.api.region.domain.entity.Region;

import java.util.List;
import java.util.Optional;

public interface RegionRepository {

    List<Region> listByCountryId(Long countryId);

    List<Region> listByCountryIdAndLanguageCode(Long countryId, String languageCode);

    Optional<Region> findById(Long id);

    Optional<Region> findByRegionCodeAndCountryCode(String regionCode, String countryCode);
}
