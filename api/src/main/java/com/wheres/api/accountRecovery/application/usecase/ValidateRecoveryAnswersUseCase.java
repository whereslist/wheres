package com.wheres.api.accountRecovery.application.usecase;

import com.wheres.api.accountRecovery.application.dto.AccountRecoveryRequestDTO;
import com.wheres.api.accountRecovery.application.gateway.PasswordRecoveryGateway;
import com.wheres.api.shared.exception.AccessForbiddenException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ValidateRecoveryAnswersUseCase {

    private final PasswordRecoveryGateway recoveryGateway;

    public ValidateRecoveryAnswersUseCase(PasswordRecoveryGateway recoveryGateway) {
        this.recoveryGateway = recoveryGateway;
    }

    /**
     * Executes the validation of security answers.
     *
     * @param answersDTO The DTO containing the user's answers.
     * @throws AccessForbiddenException if the answers are incorrect or the flow step is invalid.
     */
    @Transactional
    public void execute(AccountRecoveryRequestDTO answersDTO) {
        recoveryGateway.validateStep("AWAITING_ANSWERS");
        boolean areAnswersValid = recoveryGateway.validateSecurityAnswers(answersDTO);

        if (!areAnswersValid) {
            recoveryGateway.clearRecoverySession();
            throw new AccessForbiddenException();
        }
        recoveryGateway.advanceStep("AWAITING_PASSWORD_RESET");
    }
}