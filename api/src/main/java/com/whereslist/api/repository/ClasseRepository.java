package com.whereslist.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.whereslist.api.model.Classe;
import com.whereslist.api.model.Grupo;

public interface ClasseRepository extends JpaRepository<Classe, Long> {
	@Query("SELECT c FROM Classe c WHERE c.group = :group")
	List<Classe> findByGrupo(Grupo group);

	@Query("SELECT c FROM Classe c " + "JOIN c.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<Classe> findByTextTranslationsLanguageLanguageCode(@Param("languageCode") String languageCode);

	@Query("SELECT c FROM Classe c " + "JOIN c.group g " + "JOIN c.text t " + "JOIN t.translations tr "
			+ "WHERE g = :group AND tr.language.languageCode = :languageCode")
	List<Classe> findByGrupoAndTextTranslationsLanguageLanguageCode(@Param("group") Grupo group,
			@Param("languageCode") String languageCode);

}
