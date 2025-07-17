package com.whereslist.api.sectionCategory.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringDataSectionCategoryRepository extends JpaRepository<SectionCategoryEntity, Long> {
    @Query(
            "SELECT cs FROM SectionCategoryEntity cs "
                    + "JOIN cs.textEntity t "
                    + "JOIN t.translationEntities tr "
                    + "JOIN tr.languageEntity l "
                    + "WHERE l.languageCode = :languageCode"
    )
    List<SectionCategoryEntity> findByLanguageCode(@Param("languageCode") String languageCode);
}
