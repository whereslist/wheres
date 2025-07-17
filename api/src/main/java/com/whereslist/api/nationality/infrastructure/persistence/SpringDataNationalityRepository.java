package com.whereslist.api.nationality.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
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
