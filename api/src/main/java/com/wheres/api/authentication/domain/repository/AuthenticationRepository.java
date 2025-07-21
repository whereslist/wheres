package com.wheres.api.authentication.domain.repository;

import com.wheres.api.authentication.application.dto.LoginRequestDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.session.Session;

import java.util.Collection;

public interface AuthenticationRepository {

    String getUsername();

    Collection<? extends Session> listAllAccountSessions();

    boolean isAuthenticated();

    boolean isAccountSecurityDetail(HttpSession httpSession);

    boolean isValidSession(HttpSession httpSession);

    void login(HttpServletRequest request, LoginRequestDTO loginRequestDTO);

    void logoutAllSessions(HttpServletRequest request, HttpServletResponse response, Authentication authentication);

    void refreshUserDetail(String username);

}
