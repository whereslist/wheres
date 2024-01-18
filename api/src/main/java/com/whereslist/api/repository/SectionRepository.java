package com.whereslist.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.whereslist.api.model.Section;

public interface SectionRepository extends JpaRepository<Section, Long> {
	@Query("SELECT s FROM Section s " + "JOIN s.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<Section> findByTextTranslationsLanguageLanguageCode(@Param("languageCode") String languageCode);
}
