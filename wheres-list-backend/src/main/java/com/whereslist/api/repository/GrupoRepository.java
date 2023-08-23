package com.whereslist.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.whereslist.api.model.Grupo;

public interface GrupoRepository extends JpaRepository<Grupo, Long> {
	@Query("SELECT g FROM Grupo g " + "JOIN g.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<Grupo> findByTextTranslationsLanguageLanguageCode(@Param("languageCode") String languageCode);
}
