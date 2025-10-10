package com.wheres.api.city.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpringDataCityRepository extends JpaRepository<CityEntity, Long> {

    @Query(
            "SELECT c FROM CityEntity c "
                    + "JOIN FETCH c.regionEntity r "
                    + "WHERE r = :regionId"
    )
    List<CityEntity> findByRegionId(@Param("regionId") Long regionId);

    @Query(
            "SELECT c FROM CityEntity c "
                    + "JOIN FETCH c.regionEntity r "
                    + "WHERE c.name = :name AND r.regionCode = :regionCode"
    )
    Optional<CityEntity> findByNameAndRegionCode(String name, String regionCode);

}
