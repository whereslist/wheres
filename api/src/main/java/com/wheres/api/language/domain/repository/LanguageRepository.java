package com.wheres.api.language.domain.repository;

import com.wheres.api.language.domain.entity.Language;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;
import java.util.Optional;

public interface LanguageRepository {

    List<Language> list();

    Optional<Language> findLanguageByLanguageCode(String languageCode);

    void changeLanguageByLanguageCode(HttpServletRequest request, HttpServletResponse response, String lang);
}
