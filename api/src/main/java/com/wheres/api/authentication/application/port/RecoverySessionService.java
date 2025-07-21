package com.wheres.api.authentication.application.port;

public interface RecoverySessionService {
    void startRecovery(String username);

    void validateStep(String expectedStep);

    void advanceStep(String nextStep);

    String getRecoveryUsername();

    void clearRecoverySession();
}
