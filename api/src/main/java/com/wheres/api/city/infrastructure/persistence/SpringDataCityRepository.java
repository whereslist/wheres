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
                    + "JOIN FETCH c.textEntity t "
                    + "JOIN FETCH t.translationEntities tr "
                    + "JOIN FETCH tr.languageEntity l "
                    + "WHERE r = :regionId AND l = :languageCode"
    )
    List<CityEntity> findByRegionIdAndLanguageCode(@Param("regionId") Long regionId,
                                                   @Param("languageCode") String languageCode);

    @Query(
            "SELECT c FROM CityEntity c "
                    + "JOIN FETCH c.regionEntity r "
                    + "JOIN FETCH c.textEntity t "
                    + "WHERE t.defaultText = :name AND r.regionCode = :regionCode"
    )
    Optional<CityEntity> findByNameAndRegionCode(String name, String regionCode);

    @Query("SELECT c FROM CityEntity c "
            + "JOIN FETCH c.regionEntity r "
            + "JOIN FETCH c.textEntity t "
            + "JOIN FETCH t.translationEntities tr "
            + "JOIN FETCH tr.languageEntity l "
            + "WHERE tr.name = : cityName AND r.regionCode = :regionCode AND l.languageCode = :languageCode"
    )
    Optional<CityEntity> findByNameAndRegionCodeAndLanguageCode(@Param("cityName") String cityName,
                                                                @Param("regionCode") String regionCode,
                                                                @Param("languageCode") String languageCode);
}
