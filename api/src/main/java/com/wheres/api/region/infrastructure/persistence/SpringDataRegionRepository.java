package com.wheres.api.region.infrastructure.persistence;

import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import com.wheres.api.text.infrastructure.persistence.TextEntity;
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
public interface SpringDataRegionRepository extends JpaRepository<RegionEntity, String> {

    @Query("SELECT DISTINCT r FROM RegionEntity r " +
           "LEFT JOIN FETCH r.countryEntity c " +
           "LEFT JOIN FETCH r.textEntity t " +
           "WHERE c.countryCode = :countryCode")
    List<RegionEntity> findAllByCountryCodeAlpha3(@Param("countryCode") String countryCode);

    @Query("SELECT tr FROM TranslationEntity tr " +
           "JOIN FETCH tr.textEntity " +
           "JOIN FETCH tr.languageEntity l " +
           "WHERE tr.textEntity IN :textEntities AND l.languageCode = :languageCode")
    void loadTranslationsForTextEntities(
            @Param("textEntities") List<TextEntity> textEntities,
            @Param("languageCode") String languageCode
    );

    Optional<RegionEntity> findByRegionCodeAndCountryEntity(String regionCode, CountryEntity countryEntity);

}
