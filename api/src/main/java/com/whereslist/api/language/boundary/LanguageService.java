package com.whereslist.api.language.boundary;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

public interface LanguageService {

    List<LanguageResponseDTO> listByLanguage();

    void changeLanguage(HttpServletRequest request, HttpServletResponse response, String lang);
}
