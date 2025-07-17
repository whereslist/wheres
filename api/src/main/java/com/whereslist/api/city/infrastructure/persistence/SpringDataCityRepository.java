package com.whereslist.api.city.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringDataCityRepository extends JpaRepository<CityEntity, Long> {

    @Query(
            "SELECT c FROM CityEntity c "
            + "JOIN c.stateEntity s "
            + "WHERE s = :stateId"
    )
    List<CityEntity> findByStateId(@Param("stateId") Long stateId);

    @Query(
            "SELECT c FROM CityEntity c "
                    + "JOIN c.stateEntity s "
                    + "JOIN c.textEntity t "
                    + "JOIN t.translationEntities tr "
                    + "WHERE s = :stateId AND tr.languageEntity.languageCode = :languageCode"
    )
    List<CityEntity> findByStateIdAndLanguageCode(@Param("stateId") Long stateId,
                                                 @Param("languageCode") String languageCode);
}
