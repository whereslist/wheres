package com.wheres.api.nationality.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SpringDataNationalityRepository extends JpaRepository<NationalityEntity, Long> {
    @Query(
            "SELECT n FROM NationalityEntity n "
                    + "JOIN n.textEntity t "
                    + "JOIN t.translationEntities tr "
                    + "JOIN tr.languageEntity l "
                    + "WHERE l.languageCode = :languageCode"
    )
    List<NationalityEntity> findByLanguageCode(@Param("languageCode") String languageCode);
}
