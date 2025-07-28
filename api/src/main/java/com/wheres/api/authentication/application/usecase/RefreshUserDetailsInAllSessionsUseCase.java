package com.wheres.api.authentication.application.usecase;

import com.wheres.api.authentication.application.gateway.SessionManagerGateway;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class RefreshUserDetailsInAllSessionsUseCase {

    private final SessionManagerGateway sessionManagerGateway;

    public RefreshUserDetailsInAllSessionsUseCase(SessionManagerGateway sessionManagerGateway) {
        this.sessionManagerGateway = sessionManagerGateway;
    }

    /**
     * Executes the process of updating sessions for a given user.
     *
     * @param username The username whose sessions should be updated.
     */
    public void execute(String username) {
        if (username == null || username.isBlank()) {
            throw new RecordNotFoundException(username);
        }
        sessionManagerGateway.refreshUserDetailsInAllSessions(username);
    }
}
