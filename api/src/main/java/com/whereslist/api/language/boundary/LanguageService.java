package com.whereslist.api.language.boundary;

import com.whereslist.api.language.entity.Language;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

public interface LanguageService {

    List<LanguageResponseDTO> listByLanguage();

    Language getLanguageByLanguageCode(String languageCode);

    void changeLanguage(HttpServletRequest request, HttpServletResponse response, String lang);
}
