package com.wheres.api.city.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SpringDataCityRepository extends JpaRepository<CityEntity, Long> {

    @Query(
            "SELECT c FROM CityEntity c "
                    + "JOIN FETCH c.stateEntity s "
                    + "WHERE s = :stateId"
    )
    List<CityEntity> findByStateId(@Param("stateId") Long stateId);

    @Query(
            "SELECT c FROM CityEntity c "
                    + "JOIN FETCH c.stateEntity s "
                    + "JOIN FETCH c.textEntity t "
                    + "JOIN FETCH t.translationEntities tr "
                    + "JOIN FETCH tr.languageEntity l "
                    + "WHERE s = :stateId AND l = :languageCode"
    )
    List<CityEntity> findByStateIdAndLanguageCode(@Param("stateId") Long stateId,
                                                  @Param("languageCode") String languageCode);
}
