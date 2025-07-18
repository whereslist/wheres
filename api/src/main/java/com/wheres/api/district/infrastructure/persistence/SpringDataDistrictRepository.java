package com.wheres.api.district.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SpringDataDistrictRepository extends JpaRepository<DistrictEntity, Long> {

    @Query(
            "SELECT d FROM DistrictEntity d "
                    + "WHERE d.id = :cityId"
    )
    List<DistrictEntity> findByCityId(@Param("cityId") Long cityId);

    @Query(
            "SELECT d FROM DistrictEntity d "
                    + "JOIN FETCH d.cityEntity c "
                    + "JOIN FETCH d.textEntity t "
                    + "JOIN FETCH t.translationEntities tr "
                    + "JOIN FETCH tr.languageEntity l "
                    + "WHERE c = :cityId AND l.languageCode = :languageCode"

    )
    List<DistrictEntity> findByCityIdAndLanguageCode(@Param("cityId") Long cityId,
                                                     @Param("languageCode") String languageCode);
}
