package com.wheres.api.accountRecovery.application.gateway;

import com.wheres.api.accountSecurityDetail.application.dto.AccountSecurityDetailRequestDTO;

public interface PasswordRecoveryGateway {
    void startRecovery(String username);

    void validateStep(String expectedStep);

    void advanceStep(String nextStep);

    String getRecoveryUsername();

    boolean validateSecurityAnswers(AccountSecurityDetailRequestDTO answers);

    void clearRecoverySession();
}