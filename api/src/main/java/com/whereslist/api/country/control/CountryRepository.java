package com.whereslist.api.country.control;

import com.whereslist.api.country.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CountryRepository extends JpaRepository<Country, Long> {
    @Query("SELECT c FROM Country c " + "JOIN c.text t " + "JOIN t.translations tr "
            + "WHERE tr.language.languageCode = :languageCode")
    List<Country> findByLanguageCodeForTextTranslations(@Param("languageCode") String languageCode);

    @Query("SELECT c FROM Country c WHERE c.countryCodeAlpha2 = :countryCodeAlpha2")
    Optional<Country> findCountryByCountryCodeAlpha2(@Param("countryCodeAlpha2") String countryCodeAlpha2);

    @Query("SELECT c FROM Country c WHERE c.countryCodeAlpha3 = :countryCodeAlpha3")
    Optional<Country> findCountryByCountryCodeAlpha3(@Param("countryCodeAlpha3") String countryCodeAlpha3);
}
