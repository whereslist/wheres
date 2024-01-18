package com.whereslist.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.whereslist.api.model.Category;
import com.whereslist.api.model.Classe;

public interface CategoryRepository extends JpaRepository<Category, Long> {
	@Query("SELECT c FROM Category c WHERE c.classe = :classe")
	List<Category> findByClasse(Classe classe);

	@Query("SELECT c FROM Category c " + "JOIN c.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<Category> findByTextTranslationsLanguageLanguageCode(@Param("languageCode") String languageCode);

	@Query("SELECT c FROM Category c " + "JOIN c.classe cl " + "JOIN c.text t " + "JOIN t.translations tr "
			+ "WHERE cl = :classe AND tr.language.languageCode = :languageCode")
	List<Category> findByClasseAndTextTranslationsLanguageLanguageCode(@Param("classe") Classe classe,
			@Param("languageCode") String languageCode);
}
