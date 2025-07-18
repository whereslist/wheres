package com.wheres.api.language.infrastructure.rest;

import com.wheres.api.language.application.dto.LanguageResponseDTO;
import com.wheres.api.language.application.usecase.ChangeLanguageByLanguageCode;
import com.wheres.api.language.application.usecase.ListLanguageByLanguageCode;
import com.wheres.api.language.infrastructure.presenter.LanguagePresenter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LanguageController {

    private final ListLanguageByLanguageCode listLanguageByLanguageCode;
    private final ChangeLanguageByLanguageCode changeLanguageByLanguageCodeUseCase;
    private final LanguagePresenter languagePresenter;

    public LanguageController(ListLanguageByLanguageCode listLanguageByLanguageCode,
                              ChangeLanguageByLanguageCode changeLanguageByLanguageCodeUseCase,
                              LanguagePresenter languagePresenter) {
        this.listLanguageByLanguageCode = listLanguageByLanguageCode;
        this.changeLanguageByLanguageCodeUseCase = changeLanguageByLanguageCodeUseCase;
        this.languagePresenter = languagePresenter;
    }

    @GetMapping("/public/languages")
    public ResponseEntity<List<LanguageResponseDTO>> listByLanguage() {
        var languagesDomain = listLanguageByLanguageCode.execute();
        var dto = languagePresenter.toDTO(languagesDomain);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/public/languages/change-language")
    public ResponseEntity<Void> changeLanguage(HttpServletRequest request,
                                               HttpServletResponse response,
                                               @RequestParam("lang") String lang) {
        changeLanguageByLanguageCodeUseCase.execute(request, response, lang);
        return ResponseEntity.ok().build();
    }

}
