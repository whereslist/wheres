package com.whereslist.api.country.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SpringDataCountryRepository extends JpaRepository<CountryEntity, Long> {
    @Query(
            "SELECT c FROM CountryEntity c "
                    + "JOIN c.textEntity t "
                    + "JOIN t.translationEntities tr "
                    + "JOIN tr.languageEntity l "
                    + "WHERE l.languageCode = :languageCode"
    )
    List<CountryEntity> findByLanguageCode(@Param("languageCode") String languageCode);
}
