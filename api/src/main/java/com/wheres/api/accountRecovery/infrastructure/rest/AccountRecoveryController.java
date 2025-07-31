package com.wheres.api.accountRecovery.infrastructure.rest;

import com.wheres.api.account.application.dto.NewPasswordDTO;
import com.wheres.api.accountSecurityDetail.application.dto.AccountSecurityDetailRequestDTO;
import com.wheres.api.accountRecovery.application.usecase.InitiatePasswordRecoveryUseCase;
import com.wheres.api.accountRecovery.application.usecase.ResetPasswordAfterRecoveryUseCase;
import com.wheres.api.accountRecovery.application.usecase.ValidateRecoveryAnswersUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class AccountRecoveryController {

    private final InitiatePasswordRecoveryUseCase initiatePasswordRecoveryUseCase;
    private final ValidateRecoveryAnswersUseCase validateRecoveryAnswersUseCase;
    private final ResetPasswordAfterRecoveryUseCase resetPasswordAfterRecoveryUseCase;

    public AccountRecoveryController(
            InitiatePasswordRecoveryUseCase initiatePasswordRecoveryUseCase,
            ValidateRecoveryAnswersUseCase validateRecoveryAnswersUseCase,
            ResetPasswordAfterRecoveryUseCase resetPasswordAfterRecoveryUseCase) {
        this.initiatePasswordRecoveryUseCase = initiatePasswordRecoveryUseCase;
        this.validateRecoveryAnswersUseCase = validateRecoveryAnswersUseCase;
        this.resetPasswordAfterRecoveryUseCase = resetPasswordAfterRecoveryUseCase;
    }

    @PostMapping("/password-recovery/initiate")
    public ResponseEntity<Map<String, String>> initiatePasswordRecovery(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        initiatePasswordRecoveryUseCase.execute(username);
        return ResponseEntity.ok(Map.of("message", "Recovery process started. Please validate your security information."));
    }

    @PostMapping("/password-recovery/validate-answers")
    public ResponseEntity<Map<String, String>> validateAnswers(@RequestBody @Valid AccountSecurityDetailRequestDTO answersDTO) {
        validateRecoveryAnswersUseCase.execute(answersDTO);
        return ResponseEntity.ok(Map.of("message", "Information validated successfully. You can now reset your password."));
    }

    @PostMapping("/password-recovery/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@RequestBody @Valid NewPasswordDTO passwordDTO) {
        resetPasswordAfterRecoveryUseCase.execute(passwordDTO);
        return ResponseEntity.ok(Map.of("message", "Password reset successfully."));
    }

}
