package com.wheres.api.region.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link RegionEntity} entities.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public interface SpringDataRegionRepository extends JpaRepository<RegionEntity, Long> {
    @Query(
            "SELECT r FROM RegionEntity r "
                    + "JOIN FETCH r.countryEntity c "
                    + "WHERE c.id = :countryId"
    )
    List<RegionEntity> findByCountryId(@Param("countryId") Long countryId);

    @Query(
            "SELECT r FROM RegionEntity r "
                    + "JOIN FETCH r.countryEntity c "
                    + "JOIN FETCH r.textEntity t "
                    + "JOIN FETCH t.translationEntities tr "
                    + "JOIN FETCH tr.languageEntity l "
                    + "WHERE c.id = :countryId AND l.languageCode = :languageCode"
    )
    List<RegionEntity> findByCountryIdAndLanguageCode(@Param("countryId") Long countryId,
                                                      @Param("languageCode") String languageCode);

    @Query(
            "SELECT r FROM RegionEntity r "
                    + "JOIN FETCH r.countryEntity c "
                    + "WHERE r.regionCode = :regionCode AND c.countryCodeAlpha2 = :countryCode"
    )
    Optional<RegionEntity> findByRegionCodeAndCountry_CountryCodeAlpha2(@Param("regionCode") String regionCode,
                                                                        @Param("countryCode") String countryCode);

}
