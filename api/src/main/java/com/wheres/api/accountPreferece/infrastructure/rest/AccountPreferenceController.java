package com.wheres.api.accountPreferece.infrastructure.rest;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.accountPreferece.application.dto.AccountPreferenceResponseDTO;
import com.wheres.api.accountPreferece.application.dto.UpdateAccountPreferenceRequestDTO;
import com.wheres.api.accountPreferece.application.usecase.UpdateAccountPreferenceUseCase;
import com.wheres.api.accountPreferece.infrastructure.presenter.AccountPreferencePresenter;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/preferences")
@Validated
public class AccountPreferenceController {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final UpdateAccountPreferenceUseCase updateAccountPreferenceUseCase;
    private final AccountPreferencePresenter accountPreferencePresenter;

    public AccountPreferenceController(GetCurrentAccountUseCase getCurrentAccountUseCase,
                                       UpdateAccountPreferenceUseCase updateAccountPreferenceUseCase,
                                       AccountPreferencePresenter accountPreferencePresenter) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.updateAccountPreferenceUseCase = updateAccountPreferenceUseCase;
        this.accountPreferencePresenter = accountPreferencePresenter;
    }

    @GetMapping("/my-preferences")
    public ResponseEntity<AccountPreferenceResponseDTO> getMyPreferences() {
        var account = getCurrentAccountUseCase.execute();
        var preferences = account.getAccountPreference();

        var dto = accountPreferencePresenter.toDTO(preferences);

        return ResponseEntity.ok(dto);
    }

    @PutMapping("/my-preferences")
    public ResponseEntity<Void> updateMyPreferences(@RequestBody @Valid UpdateAccountPreferenceRequestDTO dto) {
        updateAccountPreferenceUseCase.execute(dto);
        return ResponseEntity.noContent().build();
    }
}
