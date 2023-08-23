package com.whereslist.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.whereslist.api.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
	@Query("SELECT c FROM Category c " + "JOIN c.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<Category> findByTextTranslationsLanguageLanguageCode(@Param("languageCode") String languageCode);
}
