package com.wheres.api.accountRecovery.application.gateway;

import com.wheres.api.accountRecovery.application.dto.AccountRecoveryRequestDTO;

public interface PasswordRecoveryGateway {
    void startRecovery(String username);

    void validateStep(String expectedStep);

    void advanceStep(String nextStep);

    String getRecoveryUsername();

    boolean validateSecurityAnswers(AccountRecoveryRequestDTO answers);

    void clearRecoverySession();
}