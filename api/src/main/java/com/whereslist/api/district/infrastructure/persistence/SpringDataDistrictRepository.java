package com.whereslist.api.district.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringDataDistrictRepository extends JpaRepository<DistrictEntity, Long> {

    @Query(
            "SELECT d FROM DistrictEntity d "
                    + "WHERE d.id = :cityId"
    )
    List<DistrictEntity> findByCityId(@Param("cityId") Long cityId);

    @Query(
            "SELECT d FROM DistrictEntity d "
                    + "JOIN d.cityEntity c "
                    + "JOIN d.textEntity t "
                    + "JOIN t.translationEntities tr "
                    + "JOIN tr.languageEntity l "
                    + "WHERE c = :cityId AND l.languageCode = :languageCode"

    )
    List<DistrictEntity> findByCityIdAndLanguageCode(@Param("cityId") Long cityId,
                                                     @Param("languageCode") String languageCode);
}
