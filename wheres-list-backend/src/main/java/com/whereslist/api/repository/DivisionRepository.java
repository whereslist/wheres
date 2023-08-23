package com.whereslist.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.whereslist.api.model.Division;

public interface DivisionRepository extends JpaRepository<Division, Long> {
	@Query("SELECT d FROM Division d " + "JOIN d.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<Division> findByTextTranslationsLanguageLanguageCode(@Param("languageCode") String languageCode);
}
