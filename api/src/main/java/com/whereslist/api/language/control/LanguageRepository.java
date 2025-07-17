package com.whereslist.api.language.control;

import com.whereslist.api.language.entity.LanguageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LanguageRepository extends JpaRepository<LanguageEntity, String> {
    @Query("SELECT l FROM LanguageEntity l WHERE l.languageCode = :languageCode")
    LanguageEntity findByLanguageCode(@Param("languageCode") String languageCode);

}
