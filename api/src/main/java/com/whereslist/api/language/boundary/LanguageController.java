package com.whereslist.api.language.boundary;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LanguageController {

    private final LanguageService languageService;

    public LanguageController(LanguageService languageService) {
        this.languageService = languageService;
    }

    @GetMapping("/public/languages")
    public List<LanguageResponseDTO> listByLanguage() {
        return languageService.listByLanguage();
    }

    @PostMapping("/public/languages/change-language")
    public ResponseEntity<Void> changeLanguage(HttpServletRequest request, HttpServletResponse response, @RequestParam("lang") String lang) {
        languageService.changeLanguage(request, response, lang);
        return ResponseEntity.ok().build();
    }

}
