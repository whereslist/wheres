package com.whereslist.api.accountAuth.boundary;

import com.whereslist.api.account.boundary.LoginRequestDTO;
import com.whereslist.api.account.entity.Account;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.session.Session;

import java.util.Collection;

public interface AccountAuthService {

    String getUsername();

    Collection<? extends Session> listAllAccountSessions();

    boolean isAuthenticated();

    boolean isAccountSecurityDetail(HttpSession httpSession);

    boolean isValidSession(HttpSession httpSession);

    void login(HttpServletRequest request, LoginRequestDTO loginRequestDTO);

    void logoutAllSessions(HttpServletRequest request, HttpServletResponse response, Authentication authentication);

    void refreshUserDetail(HttpSession session, String username);

    void refreshAuthority(Account account);

}
