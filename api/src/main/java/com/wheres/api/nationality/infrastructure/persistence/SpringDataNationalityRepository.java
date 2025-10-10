package com.wheres.api.nationality.infrastructure.persistence;

import com.wheres.api.text.infrastructure.persistence.TextEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SpringDataNationalityRepository extends JpaRepository<NationalityEntity, Long> {
    @Query("SELECT n FROM NationalityEntity n " +
            "JOIN FETCH n.countryEntity " +
            "JOIN FETCH n.textEntity")
    List<NationalityEntity> findAllFetchingDependencies();

    @Query("SELECT tr FROM TranslationEntity tr " +
            "WHERE tr.textEntity IN :textEntities AND tr.languageEntity.languageCode = :languageCode")
    void loadTranslationsForTextEntities(
            @Param("textEntities") List<TextEntity> textEntities,
            @Param("languageCode") String languageCode
    );
}
