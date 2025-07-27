package com.wheres.api.language.infrastructure.rest;

import com.wheres.api.language.application.dto.LanguageDTO;
import com.wheres.api.language.application.usecase.ListLanguageByLanguageCode;
import com.wheres.api.language.infrastructure.presenter.LanguagePresenter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LanguageController {

    private final ListLanguageByLanguageCode listLanguageByLanguageCode;
    private final LanguagePresenter languagePresenter;

    public LanguageController(ListLanguageByLanguageCode listLanguageByLanguageCode,
                              LanguagePresenter languagePresenter) {
        this.listLanguageByLanguageCode = listLanguageByLanguageCode;
        this.languagePresenter = languagePresenter;
    }

    @GetMapping("/public/languages")
    public ResponseEntity<List<LanguageDTO>> listByLanguage() {
        var languagesDomain = listLanguageByLanguageCode.execute();
        var dto = languagePresenter.toDTO(languagesDomain);
        return ResponseEntity.ok(dto);
    }

}
