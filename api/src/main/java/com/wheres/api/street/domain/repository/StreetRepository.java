package com.wheres.api.street.domain.repository;

import com.wheres.api.street.domain.entity.Street;

import java.util.List;
import java.util.Optional;

public interface StreetRepository {

    Optional<Street> findById(Long streetId);

    List<Street> listByDistrictId(Long districtId);

    Optional<Street> findByCodeAndCountryId(String code, Long countryId);

    Street findOrSave(Street street);

}
