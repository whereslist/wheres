package com.wheres.api.authentication.application.usecase;

import com.wheres.api.authentication.application.dto.LoginRequestDTO;
import com.wheres.api.authentication.application.gateway.AuthenticationGateway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LoginUseCaseTest {

    @Mock
    private AuthenticationGateway authenticationGateway;

    @InjectMocks
    private LoginUseCase loginUseCase;

    @Test
    @DisplayName("Should call the gateway's login method when executed")
    void execute_shouldCallGatewayLogin() {
        // Arrange
        LoginRequestDTO loginRequestDTO = new LoginRequestDTO("testuser@email.com", "password");

        // Act
        loginUseCase.execute(loginRequestDTO);

        // Assert
        verify(authenticationGateway, times(1)).login(loginRequestDTO);
    }
}