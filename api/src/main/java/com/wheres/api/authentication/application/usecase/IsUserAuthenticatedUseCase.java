package com.wheres.api.authentication.application.usecase;

import com.wheres.api.authentication.application.gateway.AuthenticationInfoGateway;
import org.springframework.stereotype.Service;

@Service
public class IsUserAuthenticatedUseCase {

    private final AuthenticationInfoGateway authenticationInfoGateway;

    public IsUserAuthenticatedUseCase(AuthenticationInfoGateway authenticationInfoGateway) {
        this.authenticationInfoGateway = authenticationInfoGateway;
    }

    /**
     * @return true if there is an authenticated user in the session, false otherwise.
     */
    public boolean execute() {
        return authenticationInfoGateway.isAuthenticated();
    }
}