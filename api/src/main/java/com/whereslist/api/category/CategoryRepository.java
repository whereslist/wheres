package com.whereslist.api.category;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.whereslist.api.categoryDivision.Division;

public interface CategoryRepository extends JpaRepository<Category, Long> {
	@Query("SELECT c FROM Category c WHERE c.division = :division")
	List<Category> findByDivision(Division division);

	@Query("SELECT c FROM Category c " + "JOIN c.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<Category> findByTextTranslationsLanguageLanguageCode(@Param("languageCode") String languageCode);

	@Query("SELECT c FROM Category c " + "JOIN c.division d " + "JOIN c.text t " + "JOIN t.translations tr "
			+ "WHERE d = :division AND tr.language.languageCode = :languageCode")
	List<Category> findByDivisionAndTextTranslationsLanguageLanguageCode(@Param("division") Division division,
			@Param("languageCode") String languageCode);
}
