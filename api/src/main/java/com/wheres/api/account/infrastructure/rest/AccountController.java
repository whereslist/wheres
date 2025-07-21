package com.wheres.api.account.infrastructure.rest;

import com.wheres.api.account.application.dto.*;
import com.wheres.api.account.application.usecase.*;
import com.wheres.api.account.infrastructure.presenter.AccountPresenter;
import com.wheres.api.shared.exception.ElementAlreadyPresentException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AccountController {

    private final CreateAccountUseCase createAccountUseCase;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final UpdateAccountDetailsUseCase updateAccountDetailsUseCase;
    private final UpdateUsernameUseCase updateUsernameUseCase;
    private final UpdatePasswordUseCase updatePasswordUseCase;
    private final DeleteCurrentAccountUseCase deleteCurrentAccountUseCase;
    private final AccountPresenter accountPresenter;

    public AccountController(
            CreateAccountUseCase createAccountUseCase,
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            UpdateAccountDetailsUseCase updateAccountDetailsUseCase,
            UpdateUsernameUseCase updateUsernameUseCase,
            UpdatePasswordUseCase updatePasswordUseCase,
            DeleteCurrentAccountUseCase deleteCurrentAccountUseCase,
            AccountPresenter accountPresenter) {
        this.createAccountUseCase = createAccountUseCase;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.updateAccountDetailsUseCase = updateAccountDetailsUseCase;
        this.updateUsernameUseCase = updateUsernameUseCase;
        this.updatePasswordUseCase = updatePasswordUseCase;
        this.deleteCurrentAccountUseCase = deleteCurrentAccountUseCase;
        this.accountPresenter = accountPresenter;
    }

    @PostMapping("/public/accounts")
    public ResponseEntity<Void> create(@RequestBody @Valid AccountRequestDTO accountRequestDTO) {
        createAccountUseCase.execute(accountRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/auth/accounts/current")
    public ResponseEntity<AccountResponseDTO> getCurrentAccount() {
        var account = getCurrentAccountUseCase.execute();
        var dto = accountPresenter.toAccountDTO(account);
        return ResponseEntity.ok(dto);
    }

    @PatchMapping("/auth/accounts/current/details")
    public ResponseEntity<Void> patchAccountDetails(@RequestBody @Valid UpdateAccountDetailsRequestDTO updateAccountDetailsRequestDTO) {
        updateAccountDetailsUseCase.execute(updateAccountDetailsRequestDTO);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/auth/accounts/current/username")
    public ResponseEntity<Void> patchUsername(@RequestBody @Valid UsernameRequestDTO usernameRequestDTO) {
        try {
            updateUsernameUseCase.execute(usernameRequestDTO.username());
            return ResponseEntity.ok().build();
        } catch (ElementAlreadyPresentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PatchMapping("/auth/accounts/current/password")
    public ResponseEntity<Void> patchPassword(@RequestBody @Valid PasswordRequestDTO passwordRequestDTO) {
        updatePasswordUseCase.execute(passwordRequestDTO);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/auth/accounts/current")
    public ResponseEntity<Void> deleteCurrentAccount() {
        deleteCurrentAccountUseCase.execute();
        return ResponseEntity.noContent().build();
    }
}