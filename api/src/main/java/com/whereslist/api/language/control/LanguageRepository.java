package com.whereslist.api.language.control;

import com.whereslist.api.language.entity.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LanguageRepository extends JpaRepository<Language, String> {

    @Query("SELECT l FROM Language l WHERE l.languageCode = :languageCode")
    Language findByLanguageCode(@Param("languageCode") String languageCode);

}
