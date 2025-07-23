package com.wheres.api.authentication.application.getway;

import com.wheres.api.authentication.application.dto.LoginRequestDTO;

public interface AuthenticationGateway {
    void login(LoginRequestDTO loginRequestDTO);
}