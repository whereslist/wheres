package com.wheres.api.authentication.infrastructure.rest;

import com.wheres.api.account.application.dto.PasswordRequestDTO;
import com.wheres.api.account.application.dto.UsernameRequestDTO;
import com.wheres.api.accountSecurityDetail.application.dto.AccountSecurityDetailRequestDTO;
import com.wheres.api.accountSecurityDetail.application.dto.AccountSecurityDetailResponseDTO;
import com.wheres.api.authentication.domain.repository.AuthenticationRepository;
import com.wheres.api.authentication.application.dto.LoginRequestDTO;
import com.wheres.api.shared.exception.AccessForbiddenException;
import com.wheres.api.shared.exception.ArgumentNullException;
import com.wheres.api.shared.exception.RecordNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthenticationController {


    private static final String ACCOUNT_SECURITY_DETAIL = "ACCOUNT_SECURITY_DETAIL";


    private final AuthenticationRepository authenticationRepository;

    public AuthenticationController(AuthenticationRepository authenticationRepository) {
        this.authenticationRepository = authenticationRepository;
    }

    @GetMapping("/auth/authentication/current-username")
    public String getUsername(@AuthenticationPrincipal UserDetails userDetails) {
        return userDetails.getUsername();
    }

    @GetMapping("/public/authentication/is-auth")
    public boolean isAuthenticated() {
        return authenticationRepository.isAuthenticated();
    }

    @GetMapping("/public/authentication/is-account-security-detail")
    public boolean isAccountSecurityDetail(HttpSession httpSession) {
        return authenticationRepository.isAccountSecurityDetail(httpSession);
    }

    @GetMapping("/public/authentication/is-valid-session")
    public boolean isValidSession(HttpSession httpSession) {
        return authenticationRepository.isValidSession(httpSession);
    }

    @GetMapping("/auth/authentication/logout-sessions")
    public ResponseEntity<Void> logoutAllSessions(HttpServletRequest request, HttpServletResponse response,
                                                  Authentication authentication) {
        authenticationRepository.logoutAllSessions(request, response, authentication);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/public/account-security-details/find-security-detail")
    public ResponseEntity<?> findSecurityDetailsByUsername(@RequestBody(required = false) @Valid UsernameRequestDTO username,
                                                           HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null) {
            session = request.getSession(true);
        }

        if (username.username() == null) {
            throw new IllegalArgumentException("Username cannot be null");
        }

        AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = accountSecurityDetailResponseMapper
                .toDTO(accountRepository.findAccountByUsername(username.username())
                        .orElseThrow(() -> new RecordNotFoundException(username.username())));

        session.setAttribute(ACCOUNT_SECURITY_DETAIL, accountSecurityDetailResponseDTO);

        Map<String, String> response = new HashMap<>();
        response.put("redirectUrl", "/api/public/account-security-details/questions-validation");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/public/account-security-details/change-password")
    public ResponseEntity<Void> changePassword(HttpSession session,
                                               @RequestBody(required = false) @Valid PasswordRequestDTO password) {

        AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = (AccountSecurityDetailResponseDTO) session
                .getAttribute(ACCOUNT_SECURITY_DETAIL);

        if (accountSecurityDetailResponseDTO == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        accountRepository.changePassword(accountSecurityDetailResponseDTO.username(), password);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/public/account-security-details/questions-validation")
    public String questionsValidation(HttpSession session, @RequestBody(required = false) @Valid AccountSecurityDetailRequestDTO accountSecurityDetailRequestDTO) {

        AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = (AccountSecurityDetailResponseDTO) session
                .getAttribute(ACCOUNT_SECURITY_DETAIL);

        if (accountSecurityDetailResponseDTO == null) {

            throw new ArgumentNullException("Response");
        }

        if (!accountSecurityDetailRepository.questionsValidation(accountSecurityDetailRequestDTO,
                accountSecurityDetailResponseDTO)) {
            session.removeAttribute(SECURITY_DETAIL);
            throw new AccessForbiddenException();
        }

        session.setAttribute(ACCOUNT_SECURITY_DETAIL, accountSecurityDetailResponseDTO);
        return "redirect:/api/public/accounts/change-password";
    }

    @PostMapping("/public/authentication/login")
    public ResponseEntity<Void> login(HttpServletRequest request, @RequestBody LoginRequestDTO loginRequestDTO) {
        authenticationRepository.login(request, loginRequestDTO);
        return ResponseEntity.ok().build();
    }

}
