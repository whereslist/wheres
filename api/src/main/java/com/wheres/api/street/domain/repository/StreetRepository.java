package com.wheres.api.street.domain.repository;

import com.wheres.api.street.domain.entity.Street;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StreetRepository {

    Optional<Street> findById(Long streetId);

    List<Street> listByLocalityId(Long localityId);

    Optional<Street> findByCodeAndCountryId(String code, UUID countryId);

    Street findOrSave(Street street);

}
