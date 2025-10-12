package com.wheres.api.sectionCategory.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;


public interface SpringDataSectionCategoryRepository extends JpaRepository<SectionCategoryEntity, UUID> {
    @Query(
            "SELECT cs FROM SectionCategoryEntity cs "
                    + "JOIN FETCH cs.textEntity t "
                    + "JOIN FETCH t.translationEntities tr "
                    + "JOIN FETCH tr.languageEntity l "
                    + "WHERE l.languageCode = :languageCode"
    )
    List<SectionCategoryEntity> findByLanguageCode(@Param("languageCode") String languageCode);
}
