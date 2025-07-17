package com.whereslist.api.city.domain.repository;

import com.whereslist.api.city.domain.entity.City;

import java.util.List;
import java.util.Optional;

public interface CityRepository {

    List<City> listByStateId(Long stateId);

    List<City> listByStateIdAndLanguageCode(Long stateId, String languageCode);

    Optional<City> findById(Long cityId);
}