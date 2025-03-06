package com.whereslist.api.category.control;

import com.whereslist.api.category.entity.Category;
import com.whereslist.api.categoryDivision.entity.CategoryDivision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    @Query("SELECT c FROM Category c WHERE c.categoryDivision = :division")
    List<Category> findByDivision(CategoryDivision division);

    @Query("SELECT c FROM Category c " + "JOIN c.text t " + "JOIN t.translations tr "
            + "WHERE tr.language.languageCode = :languageCode")
    List<Category> findByTextTranslationsLanguageLanguageCode(@Param("languageCode") String languageCode);

    @Query("SELECT c FROM Category c " + "JOIN c.categoryDivision d " + "JOIN c.text t " + "JOIN t.translations tr "
            + "WHERE d = :division AND tr.language.languageCode = :languageCode")
    List<Category> findByDivisionAndTextTranslationsLanguageLanguageCode(@Param("division") CategoryDivision division,
                                                                         @Param("languageCode") String languageCode);

    @Query("SELECT c FROM Category c " + "JOIN c.text t " + "JOIN t.translations tr "
            + "WHERE tr.language.languageCode = :languageCode AND c.id = :categoryId")
    Category findByTextTranslationsLanguageLanguageCodeAndCategoryId(@Param("languageCode") String languageCode, @Param("categoryId") Long categoryId);
}
