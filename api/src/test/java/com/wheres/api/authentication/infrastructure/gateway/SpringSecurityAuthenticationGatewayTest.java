package com.wheres.api.authentication.infrastructure.gateway;

import com.wheres.api.authentication.application.dto.LoginRequestDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.web.context.HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY;

@ExtendWith(MockitoExtension.class)
class SpringSecurityAuthenticationGatewayTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpSession session;
    @Mock
    private Authentication authentication;

    @InjectMocks
    private SpringSecurityAuthenticationGateway authenticationGateway;

    @Test
    @DisplayName("Should authenticate and create a security session")
    void login_shouldAuthenticateAndCreateSecuritySession() {
        // Arrange
        LoginRequestDTO loginDTO = new LoginRequestDTO("testuser@email.com", "password");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);

        when(request.getSession(true)).thenReturn(session);

        // Act
        authenticationGateway.login(loginDTO);

        // Assert
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));

        verify(request, times(1)).getSession(true);

        verify(session, times(1)).setAttribute(eq(SPRING_SECURITY_CONTEXT_KEY), any(SecurityContext.class));
    }
}