package com.wheres.api.locality.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SpringDataLocalityRepository extends JpaRepository<LocalityEntity, Long> {

    @Query(
            "SELECT d FROM LocalityEntity d "
                    + "WHERE d.id = :cityId"
    )
    List<LocalityEntity> findByCityId(@Param("cityId") Long cityId);

    @Query(
            "SELECT d FROM LocalityEntity d "
                    + "JOIN FETCH d.cityEntity c "
                    + "JOIN FETCH d.textEntity t "
                    + "JOIN FETCH t.translationEntities tr "
                    + "JOIN FETCH tr.languageEntity l "
                    + "WHERE c = :cityId AND l.languageCode = :languageCode"

    )
    List<LocalityEntity> findByCityIdAndLanguageCode(@Param("cityId") Long cityId,
                                                     @Param("languageCode") String languageCode);
}
