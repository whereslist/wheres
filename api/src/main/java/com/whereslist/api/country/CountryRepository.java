package com.whereslist.api.country;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CountryRepository extends JpaRepository<Country, Long> {
	@Query("SELECT c FROM Country c " + "JOIN c.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<Country> findByLanguageCodeForTextTranslations(@Param("languageCode") String languageCode);
}
