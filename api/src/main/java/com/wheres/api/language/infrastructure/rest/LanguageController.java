package com.wheres.api.language.infrastructure.rest;

import com.wheres.api.accountPreference.application.usecase.UpdateUserLanguagePreferenceUseCase;
import com.wheres.api.language.application.dto.LanguageDTO;
import com.wheres.api.language.application.dto.UpdateLanguageRequestDTO;
import com.wheres.api.language.application.usecase.ListLanguageByLanguageCode;
import com.wheres.api.language.infrastructure.presenter.LanguagePresenter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.LocaleResolver;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api")
public class LanguageController {

    private final ListLanguageByLanguageCode listLanguageByLanguageCode;
    private final UpdateUserLanguagePreferenceUseCase updateUserLanguagePreferenceUseCase;
    private final LanguagePresenter languagePresenter;
    private final LocaleResolver localeResolver;

    public LanguageController(ListLanguageByLanguageCode listLanguageByLanguageCode,
                              UpdateUserLanguagePreferenceUseCase updateUserLanguagePreferenceUseCase,
                              LanguagePresenter languagePresenter,
                              LocaleResolver localeResolver) {
        this.listLanguageByLanguageCode = listLanguageByLanguageCode;
        this.updateUserLanguagePreferenceUseCase = updateUserLanguagePreferenceUseCase;
        this.languagePresenter = languagePresenter;
        this.localeResolver = localeResolver;
    }

    @GetMapping("/public/languages")
    public ResponseEntity<List<LanguageDTO>> listByLanguage() {
        var languagesDomain = listLanguageByLanguageCode.execute();
        var dto = languagePresenter.toDTO(languagesDomain);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/public/languages/select")
    public ResponseEntity<Void> selectLanguage(@RequestBody @Valid UpdateLanguageRequestDTO dto,
                                               HttpServletRequest request,
                                               HttpServletResponse response) {
        Locale newLocale = Locale.forLanguageTag(dto.languageCode());
        localeResolver.setLocale(request, response, newLocale);

        updateUserLanguagePreferenceUseCase.execute(dto.languageCode());

        return ResponseEntity.noContent().build();
    }

}
