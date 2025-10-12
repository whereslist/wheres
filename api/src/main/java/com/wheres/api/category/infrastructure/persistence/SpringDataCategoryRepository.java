package com.wheres.api.category.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface SpringDataCategoryRepository extends JpaRepository<CategoryEntity, UUID> {

    @Query(
            "SELECT c FROM CategoryEntity c "
                    + "JOIN FETCH c.sectionCategoryEntity s "
                    + "WHERE s.id = :sectionId"
    )
    List<CategoryEntity> findBySectionId(@Param("sectionId") UUID sectionId);

    @Query(
            "SELECT c FROM CategoryEntity c "
                    + "JOIN FETCH c.textEntity t "
                    + "JOIN FETCH t.translationEntities tr "
                    + "JOIN FETCH tr.languageEntity l "
                    + "WHERE l.languageCode = :languageCode"
    )
    List<CategoryEntity> findByLanguageCode(@Param("languageCode") String languageCode);

    @Query(
            "SELECT c FROM CategoryEntity c "
                    + "JOIN FETCH c.sectionCategoryEntity s "
                    + "JOIN FETCH c.textEntity t "
                    + "JOIN FETCH t.translationEntities tr "
                    + "JOIN FETCH tr.languageEntity l "
                    + "WHERE s = :sectionId AND l = :languageCode"
    )
    List<CategoryEntity> findBySectionIdAndLanguageCode(@Param("sectionId") UUID sectionId,
                                                        @Param("languageCode") String languageCode);

    @Query(
            "SELECT c FROM CategoryEntity c "
                    + "JOIN FETCH c.textEntity t "
                    + "WHERE LOWER(t.defaultText) LIKE LOWER(CONCAT('%', :name, '%'))"
    )
    List<CategoryEntity> findByNameContainingIgnoreCase(@Param("name") String name);

    @Query(
            "SELECT c FROM CategoryEntity c "
                    + "JOIN FETCH c.textEntity t "
                    + "JOIN FETCH t.translationEntities tr "
                    + "JOIN FETCH tr.languageEntity l "
                    + "WHERE LOWER(t.defaultText) LIKE LOWER(CONCAT('%', :name, '%')) "
                    + "AND l.languageCode = :languageCode"
    )
    List<CategoryEntity> findByNameContainingIgnoreCaseAndLanguageCode(@Param("name") String name,
                                                                       @Param("languageCode") String languageCode);
}
