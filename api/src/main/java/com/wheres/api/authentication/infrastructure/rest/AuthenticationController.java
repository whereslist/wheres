package com.wheres.api.authentication.infrastructure.rest;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.infrastructure.presenter.AccountPresenter;
import com.wheres.api.authentication.application.dto.AuthenticationStatusDTO;
import com.wheres.api.authentication.application.dto.LoginRequestDTO;
import com.wheres.api.authentication.application.usecase.LoginUseCase;
import com.wheres.api.shared.exception.AccountNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthenticationController {

    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final LoginUseCase loginUseCase;
    private final AccountPresenter accountPresenter;

    public AuthenticationController(
            GetCurrentAccountUseCase getCurrentAccountUseCase,
            LoginUseCase loginUseCase,
            AccountPresenter accountPresenter) {
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.loginUseCase = loginUseCase;
        this.accountPresenter = accountPresenter;
    }

    @GetMapping("/auth/status")
    public ResponseEntity<AuthenticationStatusDTO> getAuthStatus() {
        try {
            var account = getCurrentAccountUseCase.execute();
            var userDto = accountPresenter.toAccountDTO(account);
            var status = new AuthenticationStatusDTO(true, userDto);
            return ResponseEntity.ok(status);
        } catch (AccountNotFoundException e) {
            var status = new AuthenticationStatusDTO(false, null);
            return ResponseEntity.ok(status);
        }
    }

    @PostMapping("/public/login")
    public ResponseEntity<Void> login(@RequestBody @Valid LoginRequestDTO loginRequestDTO) {
        loginUseCase.execute(loginRequestDTO);
        return ResponseEntity.ok().build();
    }

}
