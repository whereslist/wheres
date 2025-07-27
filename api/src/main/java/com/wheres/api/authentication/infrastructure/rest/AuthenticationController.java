package com.wheres.api.authentication.infrastructure.rest;

import com.wheres.api.account.application.dto.PasswordRequestDTO;
import com.wheres.api.accountSecurityDetail.application.dto.AccountSecurityDetailRequestDTO;
import com.wheres.api.authentication.application.dto.LoginRequestDTO;
import com.wheres.api.authentication.application.usecase.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final IsUserAuthenticatedUseCase isUserAuthenticatedUseCase;
    private final GetCurrentUsernameUseCase getCurrentUsernameUseCase;
    private final LoginUseCase loginUseCase;
    private final InitiatePasswordRecoveryUseCase initiatePasswordRecoveryUseCase;
    private final ValidateRecoveryAnswersUseCase validateRecoveryAnswersUseCase;
    private final ResetPasswordAfterRecoveryUseCase resetPasswordAfterRecoveryUseCase;

    public AuthenticationController(
            IsUserAuthenticatedUseCase isUserAuthenticatedUseCase,
            GetCurrentUsernameUseCase getCurrentUsernameUseCase,
            LoginUseCase loginUseCase,
            InitiatePasswordRecoveryUseCase initiatePasswordRecoveryUseCase,
            ValidateRecoveryAnswersUseCase validateRecoveryAnswersUseCase,
            ResetPasswordAfterRecoveryUseCase resetPasswordAfterRecoveryUseCase) {
        this.isUserAuthenticatedUseCase = isUserAuthenticatedUseCase;
        this.getCurrentUsernameUseCase = getCurrentUsernameUseCase;
        this.loginUseCase = loginUseCase;
        this.initiatePasswordRecoveryUseCase = initiatePasswordRecoveryUseCase;
        this.validateRecoveryAnswersUseCase = validateRecoveryAnswersUseCase;
        this.resetPasswordAfterRecoveryUseCase = resetPasswordAfterRecoveryUseCase;
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getAuthStatus() {
        boolean authenticated = isUserAuthenticatedUseCase.execute();
        String username = authenticated ? getCurrentUsernameUseCase.execute() : null;

        Map<String, Object> status = new HashMap<>();
        status.put("isAuthenticated", authenticated);
        status.put("username", username);

        return ResponseEntity.ok(status);
    }

    @PostMapping("/login")
    public ResponseEntity<Void> login(@RequestBody @Valid LoginRequestDTO loginRequestDTO) {
        loginUseCase.execute(loginRequestDTO);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/password-recovery/initiate")
    public ResponseEntity<Map<String, String>> initiatePasswordRecovery(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        initiatePasswordRecoveryUseCase.execute(username);
        return ResponseEntity.ok(Map.of("message", "Processo de recuperação iniciado. Por favor, valide suas informações de segurança."));
    }

    @PostMapping("/password-recovery/validate-answers")
    public ResponseEntity<Map<String, String>> validateAnswers(@RequestBody @Valid AccountSecurityDetailRequestDTO answersDTO) {
        validateRecoveryAnswersUseCase.execute(answersDTO);
        return ResponseEntity.ok(Map.of("message", "Informações validadas com sucesso. Você já pode redefinir sua senha."));
    }

    @PostMapping("/password-recovery/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@RequestBody @Valid PasswordRequestDTO passwordDTO) {
        resetPasswordAfterRecoveryUseCase.execute(passwordDTO);
        return ResponseEntity.ok(Map.of("message", "Senha redefinida com sucesso."));
    }
}
