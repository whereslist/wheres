package com.wheres.api.authentication.application.usecase;

import com.wheres.api.authentication.application.gateway.AuthenticationInfoGateway;
import org.springframework.stereotype.Service;

@Service
public class GetCurrentUsernameUseCase {

    private final AuthenticationInfoGateway authenticationInfoGateway;

    public GetCurrentUsernameUseCase(AuthenticationInfoGateway authenticationInfoGateway) {
        this.authenticationInfoGateway = authenticationInfoGateway;
    }

    /**
     * Retrieves the username of the currently authenticated user.
     *
     * @return The username of the authenticated user, or null if there is no user.
     */
    public String execute() {
        return authenticationInfoGateway.getUsername();
    }
}