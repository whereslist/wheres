package com.whereslist.api.categorySection;

import com.whereslist.api.categorySection.entity.CategorySection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategorySectionRepository extends JpaRepository<CategorySection, Long> {
	@Query("SELECT s FROM Section s " + "JOIN s.text t " + "JOIN t.translations tr "
			+ "WHERE tr.language.languageCode = :languageCode")
	List<CategorySection> findByLanguageCodeForTextTranslations(@Param("languageCode") String languageCode);
}
