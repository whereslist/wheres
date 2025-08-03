package com.wheres.api.accountPreference.infrastructure.rest;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.accountPreference.application.dto.AccountPreferenceDTO;
import com.wheres.api.accountPreference.application.dto.UpdateAccountPreferenceRequestDTO;
import com.wheres.api.accountPreference.application.usecase.UpdateAccountPreferenceUseCase;
import com.wheres.api.accountPreference.infrastructure.presenter.AccountPreferencePresenter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Locale;

@RestController
@RequestMapping("/api/auth/accounts/me/preferences")
@Validated
public class AccountPreferenceController {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final UpdateAccountPreferenceUseCase updateAccountPreferenceUseCase;
    private final AccountPreferencePresenter accountPreferencePresenter;
    private final LocaleResolver localeResolver;

    public AccountPreferenceController(GetCurrentAccountUseCase getCurrentAccountUseCase,
                                       UpdateAccountPreferenceUseCase updateAccountPreferenceUseCase,
                                       AccountPreferencePresenter accountPreferencePresenter,
                                       LocaleResolver localeResolver) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.updateAccountPreferenceUseCase = updateAccountPreferenceUseCase;
        this.accountPreferencePresenter = accountPreferencePresenter;
        this.localeResolver = localeResolver;
    }

    @GetMapping
    public ResponseEntity<AccountPreferenceDTO> getPreferences() {
        var account = getCurrentAccountUseCase.execute();
        var preferences = account.getAccountPreference();

        var dto = accountPreferencePresenter.toDTO(preferences);

        return ResponseEntity.ok(dto);
    }

    @PutMapping
    public ResponseEntity<Void> updatePreferences(@RequestBody @Valid UpdateAccountPreferenceRequestDTO dto,
                                                  HttpServletRequest request,
                                                  HttpServletResponse response) {
        updateAccountPreferenceUseCase.execute(dto);
        if (dto.languageCode() != null) {
            Locale newLocale = Locale.forLanguageTag(dto.languageCode());
            localeResolver.setLocale(request, response, newLocale);
        }
        return ResponseEntity.noContent().build();
    }
}
