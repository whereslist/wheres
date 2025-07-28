package com.wheres.api.authentication.application.gateway;

import com.wheres.api.authentication.application.dto.LoginRequestDTO;

public interface AuthenticationGateway {
    void login(LoginRequestDTO loginRequestDTO);
}