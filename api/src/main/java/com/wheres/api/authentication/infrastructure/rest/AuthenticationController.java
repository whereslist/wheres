package com.wheres.api.authentication.infrastructure.rest;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.infrastructure.presenter.AccountPresenter;
import com.wheres.api.authentication.application.dto.AuthenticationStatusDTO;
import com.wheres.api.authentication.application.dto.LoginRequestDTO;
import com.wheres.api.authentication.application.usecase.LoginUseCase;
import com.wheres.api.shared.exception.AccountNotFoundException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthenticationController {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationController.class);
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

    @GetMapping("/public/status")
    public ResponseEntity<AuthenticationStatusDTO> getAuthStatus() {
        try {
            var account = getCurrentAccountUseCase.execute();
            var userDto = accountPresenter.toUserDTO(account);
            var status = new AuthenticationStatusDTO(true, userDto);
            return ResponseEntity.ok(status);
        } catch (AccountNotFoundException e) {
            log.info("Status check for unauthenticated user. Account not found.");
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
