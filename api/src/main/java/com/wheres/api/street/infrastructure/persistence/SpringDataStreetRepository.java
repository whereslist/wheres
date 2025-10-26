package com.wheres.api.street.infrastructure.persistence;

import com.wheres.api.city.infrastructure.persistence.CityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataStreetRepository extends JpaRepository<StreetEntity, Long> {

    Optional<StreetEntity> findByNameIgnoreCaseAndCityEntity(String name, CityEntity cityEntity);

}
