package com.wheres.api.language.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SpringDataLanguageRepository extends JpaRepository<LanguageEntity, String> {

    @Query("SELECT l FROM LanguageEntity l " +
            "WHERE l.languageCode = :languageCode")
    Optional<LanguageEntity> findByLanguageCode(@Param("languageCode") String languageCode);

}
