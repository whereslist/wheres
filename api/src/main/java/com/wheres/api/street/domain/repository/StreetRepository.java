package com.wheres.api.street.domain.repository;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.street.domain.entity.Street;

import java.util.Optional;

public interface StreetRepository {

    Optional<Street> findByNameIgnoreCaseAndCity(String name, City city);

    Street save(Street street);
}
