package com.whereslist.api.language.boundary;

import com.whereslist.api.language.entity.LanguageEntity;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

public interface LanguageService {

    List<LanguageResponseDTO> listByLanguage();

    LanguageEntity getLanguageByLanguageCode(String languageCode);

    void changeLanguage(HttpServletRequest request, HttpServletResponse response, String lang);
}
