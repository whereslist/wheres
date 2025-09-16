package com.wheres.api.country.infrastructure.persistence;

import com.wheres.api.country.domain.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpringDataCountryRepository extends JpaRepository<CountryEntity, Long> {
    @Query(
            "SELECT c FROM CountryEntity c "
                    + "JOIN FETCH c.textEntity t "
                    + "JOIN FETCH t.translationEntities tr "
                    + "JOIN FETCH tr.languageEntity l "
                    + "WHERE l.languageCode = :languageCode"
    )
    List<CountryEntity> findByLanguageCode(@Param("languageCode") String languageCode);


    @Query(
            "SELECT c FROM CountryEntity c "
                    + "WHERE c.countryCodeAlpha2 = :countryCode"
    )
    Optional<CountryEntity> findByCountryCode(@Param("countryCode") String countryCode);
}
