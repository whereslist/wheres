package com.whereslist.api.accountAuth.boundary;

import com.whereslist.api.account.boundary.LoginRequestDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AccountAuthController {

    private final AccountAuthService accountAuthService;

    public AccountAuthController(AccountAuthService accountAuthService) {
        this.accountAuthService = accountAuthService;
    }

    @GetMapping("/auth/authentication/current-username")
    public String getUsername(@AuthenticationPrincipal UserDetails userDetails) {
        return userDetails.getUsername();
    }

    @GetMapping("/public/authentication/is-auth")
    public boolean isAuthenticated() {
        return accountAuthService.isAuthenticated();
    }

    @GetMapping("/public/authentication/is-account-security-detail")
    public boolean isAccountSecurityDetail(HttpSession httpSession) {
        return accountAuthService.isAccountSecurityDetail(httpSession);
    }

    @GetMapping("/public/authentication/is-valid-session")
    public boolean isValidSession(HttpSession httpSession) {
        return accountAuthService.isValidSession(httpSession);
    }

    @PostMapping("/public/authentication/login")
    public ResponseEntity<Void> login(HttpServletRequest request, @RequestBody LoginRequestDTO loginRequestDTO) {
        accountAuthService.login(request, loginRequestDTO);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/auth/authentication/logout-sessions")
    public ResponseEntity<Void> logoutAllSessions(HttpServletRequest request, HttpServletResponse response,
                                                  Authentication authentication) {
        accountAuthService.logoutAllSessions(request, response, authentication);
        return ResponseEntity.ok().build();
    }

}
