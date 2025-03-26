package com.whereslist.api.categoryDivision.control;

import com.whereslist.api.categoryDivision.entity.CategoryDivision;
import com.whereslist.api.categorySection.entity.CategorySection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryDivisionRepository extends JpaRepository<CategoryDivision, Long> {

    @Query("SELECT cd FROM CategoryDivision cd " + "JOIN cd.text t " + "JOIN t.translations tr "
            + "WHERE tr.language.languageCode = :languageCode")
    List<CategoryDivision> findByLanguageCodeForTextTranslations(@Param("languageCode") String languageCode);

    @Query("SELECT cd FROM CategoryDivision cd " + "JOIN cd.categorySection s " + "JOIN cd.text t " + "JOIN t.translations tr "
            + "WHERE s = :categorySection AND tr.language.languageCode = :languageCode")
    List<CategoryDivision> findByCategorySectionAndLanguageCodeForTextTranslations(@Param("categorySection") CategorySection categorySection, @Param("languageCode") String languageCode);

}
