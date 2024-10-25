package com.whereslist.api.language.boundary;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.LocaleResolver;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api")
public class LanguageController {

    private final LanguageService languageService;
    private final LocaleResolver localeResolver;


    public LanguageController(LanguageService languageService, LocaleResolver localeResolver) {
        this.languageService = languageService;
        this.localeResolver = localeResolver;
    }

    @GetMapping("/public/languages")
    public @ResponseBody List<LanguageResponseDTO> listByLanguage() {
        return languageService.listByLanguage();
    }

    @PostMapping("/public/languages/change-language")
    public ResponseEntity<Void> changeLanguage(HttpServletRequest request, HttpServletResponse response, @RequestParam("lang") String lang) {
        Locale newLocale = Locale.forLanguageTag(lang);
        localeResolver.setLocale(request, response, newLocale);
        return ResponseEntity.ok().build();
    }

}
