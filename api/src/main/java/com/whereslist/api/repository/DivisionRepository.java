package com.whereslist.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.whereslist.api.model.Division;
import com.whereslist.api.model.Section;

public interface DivisionRepository extends JpaRepository<Division, Long> {
	@Query("SELECT d FROM Division d WHERE d.section = :section")
	List<Division> findBySection(Section section);

	@Query("SELECT d FROM Division d " + "JOIN d.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<Division> findByTextTranslationsLanguageLanguageCode(@Param("languageCode") String languageCode);

	@Query("SELECT d FROM Division d " + "JOIN d.section s " + "JOIN d.text t " + "JOIN t.translations tr "
			+ "WHERE s = :section AND tr.language.languageCode = :languageCode")
	List<Division> findBySectionAndTextTranslationsLanguageLanguageCode(@Param("section") Section section, @Param("languageCode") String languageCode);

}
