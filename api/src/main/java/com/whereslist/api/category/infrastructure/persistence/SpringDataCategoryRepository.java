package com.whereslist.api.category.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringDataCategoryRepository extends JpaRepository<CategoryEntity, Long> {

    @Query(
            "SELECT c FROM CategoryEntity c "
                    + "JOIN c.sectionCategoryEntity s "
                    + "WHERE s.id = :sectionId"
    )
    List<CategoryEntity> findBySectionId(@Param("sectionId") Long sectionId);

    @Query(
            "SELECT c FROM CategoryEntity c "
                    + "JOIN c.textEntity t "
                    + "JOIN t.translationEntities tr "
                    + "JOIN tr.languageEntity l "
                    + "WHERE l.languageCode = :languageCode"
    )
    List<CategoryEntity> findByLanguageCode(@Param("languageCode") String languageCode);

    @Query(
            "SELECT c FROM CategoryEntity c "
                    + "JOIN c.sectionCategoryEntity s "
                    + "JOIN c.textEntity t "
                    + "JOIN t.translationEntities tr "
                    + "JOIN tr.languageEntity l "
                    + "WHERE s = :sectionId AND l = :languageCode"
    )
    List<CategoryEntity> findBySectionIdAndLanguageCode(@Param("sectionId") Long sectionId,
                                                                         @Param("languageCode") String languageCode);
}
