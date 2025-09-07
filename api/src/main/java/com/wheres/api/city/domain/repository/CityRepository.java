package com.wheres.api.city.domain.repository;

import com.wheres.api.city.domain.entity.City;

import java.util.List;
import java.util.Optional;

public interface CityRepository {

    List<City> listByRegionId(Long regionId);

    List<City> listByRegionIdAndLanguageCode(Long regionId, String languageCode);

    Optional<City> findById(Long cityId);
}