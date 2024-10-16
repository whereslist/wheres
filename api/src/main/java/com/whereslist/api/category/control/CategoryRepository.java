package com.whereslist.api.category.control;

import com.whereslist.api.category.entity.Category;
import com.whereslist.api.categoryDivision.Division;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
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
