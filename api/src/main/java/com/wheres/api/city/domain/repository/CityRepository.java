package com.wheres.api.city.domain.repository;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.region.domain.entity.Region;

import java.util.List;
import java.util.Optional;

public interface CityRepository {

    List<City> listByRegion(Region region);

    List<City> listByRegionCode(String regionCode);

    Optional<City> findByNameIgnoreCaseAndRegion(String name, Region region);

    Optional<City> findByNameIgnoreCase(String name);

    City save(City city);
}