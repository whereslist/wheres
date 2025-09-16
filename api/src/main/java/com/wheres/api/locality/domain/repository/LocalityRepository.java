package com.wheres.api.locality.domain.repository;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.locality.domain.entity.Locality;

import java.util.List;
import java.util.Optional;

public interface LocalityRepository {

    Optional<Locality> findById(Long id);

    Optional<Locality> findByNameAndCityId(String name, Long cityId);

    List<Locality> listByCityId(Long cityId);
}
