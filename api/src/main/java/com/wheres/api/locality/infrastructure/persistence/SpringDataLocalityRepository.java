package com.wheres.api.locality.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpringDataLocalityRepository extends JpaRepository<LocalityEntity, Long> {

    @Query(
            "SELECT d FROM LocalityEntity d "
                    + "WHERE d.id = :cityId"
    )
    List<LocalityEntity> findByCityId(@Param("cityId") Long cityId);

    @Query(
            "SELECT d FROM LocalityEntity d "
                    + "JOIN FETCH d.cityEntity c "
                    + "WHERE d.name = :name AND c.id = :cityId"
    )
    Optional<LocalityEntity> findByNameAndCityId(String name, Long cityId);

}
