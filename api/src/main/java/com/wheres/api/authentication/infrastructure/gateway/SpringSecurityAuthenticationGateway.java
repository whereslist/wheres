package com.wheres.api.authentication.infrastructure.gateway;

import com.wheres.api.authentication.application.dto.LoginRequestDTO;
import com.wheres.api.authentication.application.gateway.AuthenticationGateway;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import static org.springframework.security.web.context.HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY;

@Component
public class SpringSecurityAuthenticationGateway implements AuthenticationGateway {

    private final AuthenticationManager authenticationManager;
    private final HttpServletRequest request;

    public SpringSecurityAuthenticationGateway(AuthenticationManager authenticationManager,
                                               HttpServletRequest request) {
        this.authenticationManager = authenticationManager;
        this.request = request;
    }

    @Override
    public void login(LoginRequestDTO loginRequestDTO) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequestDTO.username(), loginRequestDTO.password()));

        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);

        HttpSession session = request.getSession(true);
        session.setAttribute(SPRING_SECURITY_CONTEXT_KEY, securityContext);
    }
}