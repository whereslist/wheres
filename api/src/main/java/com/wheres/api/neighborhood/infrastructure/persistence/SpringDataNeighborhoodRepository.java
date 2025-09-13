package com.wheres.api.neighborhood.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SpringDataNeighborhoodRepository extends JpaRepository<NeighborhoodEntity, Long> {
    @Query(
            "SELECT n FROM NeighborhoodEntity n "
                    + "JOIN FETCH n.textEntity t "
                    + "JOIN FETCH t.translationEntities tr "
                    + "JOIN FETCH tr.languageEntity l "
                    + "WHERE l.languageCode = :languageCode"
    )
    List<NeighborhoodEntity> findByLanguageCode(@Param("languageCode") String languageCode);
}
