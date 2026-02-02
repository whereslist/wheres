package com.wheres.api.city.infrastructure.persistence;

import com.wheres.api.region.infrastructure.persistence.RegionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataCityRepository extends JpaRepository<CityEntity, Long> {

    List<CityEntity> findByRegionEntity(RegionEntity regionEntity);

    List<CityEntity> findByRegionEntity_RegionCode(String regionCode);

    Optional<CityEntity> findByNameIgnoreCaseAndRegionEntity(String name, RegionEntity regionEntity);
    Optional<CityEntity> findByNameIgnoreCase(String name);

}
