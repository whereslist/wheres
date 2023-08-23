package com.whereslist.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.whereslist.api.model.Country;

public interface CountryRepository extends JpaRepository<Country, Long> {
	@Query("SELECT c FROM Country c " + "JOIN c.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<Country> findByTextTranslationsLanguageLanguageCode(@Param("languageCode") String languageCode);
}
