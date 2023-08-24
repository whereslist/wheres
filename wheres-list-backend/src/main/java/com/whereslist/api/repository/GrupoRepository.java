package com.whereslist.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.whereslist.api.model.Division;
import com.whereslist.api.model.Grupo;

public interface GrupoRepository extends JpaRepository<Grupo, Long> {
	@Query("SELECT g FROM Grupo g WHERE g.division = :division")
	List<Grupo> findByDivision(Division division);

	@Query("SELECT g FROM Grupo g " + "JOIN g.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<Grupo> findByTextTranslationsLanguageLanguageCode(@Param("languageCode") String languageCode);

	@Query("SELECT g FROM Grupo g " + "JOIN g.division d " + "JOIN g.text t " + "JOIN t.translations tr "
			+ "WHERE d = :division AND tr.language.languageCode = :languageCode")
	List<Grupo> findByDivisionAndTextTranslationsLanguageLanguageCode(@Param("division") Division division,
			@Param("languageCode") String languageCode);
}
	