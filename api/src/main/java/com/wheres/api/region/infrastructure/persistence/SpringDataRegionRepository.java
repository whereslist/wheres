package com.wheres.api.region.infrastructure.persistence;

import com.wheres.api.text.infrastructure.persistence.TextEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for {@link RegionEntity} entities.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
public interface SpringDataRegionRepository extends JpaRepository<RegionEntity, UUID> {

    @Query("SELECT DISTINCT r FROM RegionEntity r " +
            "LEFT JOIN FETCH r.countryEntity c " +
            "LEFT JOIN FETCH r.textEntity t " +
            "WHERE c.countryCodeAlpha2 = :countryCode")
    List<RegionEntity> findAllByCountryCodeAlpha2(@Param("countryCode") String countryCode);

    @Query("SELECT tr FROM TranslationEntity tr " +
            "JOIN FETCH tr.textEntity " +
            "JOIN FETCH tr.languageEntity l " +
            "WHERE tr.textEntity IN :textEntities AND l.languageCode = :languageCode")
    void loadTranslationsForTextEntities(
            @Param("textEntities") List<TextEntity> textEntities,
            @Param("languageCode") String languageCode
    );

    @Query(
            "SELECT r FROM RegionEntity r "
                    + "JOIN FETCH r.countryEntity c "
                    + "WHERE r.regionCode = :regionCode AND c.countryCodeAlpha2 = :countryCode"
    )
    Optional<RegionEntity> findByRegionCodeAndCountry_CountryCodeAlpha2(
            @Param("regionCode") String regionCode,
            @Param("countryCode") String countryCode
    );

}
