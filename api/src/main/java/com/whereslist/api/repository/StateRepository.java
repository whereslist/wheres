package com.whereslist.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.whereslist.api.model.Country;
import com.whereslist.api.model.State;

public interface StateRepository extends JpaRepository<State, Long> {
	@Query("SELECT s FROM State s WHERE s.country = :country")
	List<State> findByCountry(Country country);

	@Query("SELECT s FROM State s " + "JOIN s.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<State> findByTextTranslationsLanguageLanguageCode(@Param("languageCode") String languageCode);

	@Query("SELECT s FROM State s " + "JOIN s.country c " + "JOIN s.text t " + "JOIN t.translations tr "
			+ "WHERE c = :country AND tr.language.languageCode = :languageCode")
	List<State> findByCountryAndTextTranslationsLanguageLanguageCode(@Param("country") Country country,
			@Param("languageCode") String languageCode);

}
