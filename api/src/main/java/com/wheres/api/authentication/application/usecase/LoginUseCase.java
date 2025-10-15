package com.wheres.api.authentication.application.usecase;

import com.wheres.api.authentication.application.dto.LoginRequestDTO;
import com.wheres.api.authentication.application.gateway.AuthenticationGateway;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginUseCase {

    private final AuthenticationGateway authenticationGateway;

    public LoginUseCase(AuthenticationGateway authenticationGateway) {
        this.authenticationGateway = authenticationGateway;
    }

    @Transactional
    public void execute(LoginRequestDTO loginRequestDTO) {
        authenticationGateway.login(loginRequestDTO);
    }
}