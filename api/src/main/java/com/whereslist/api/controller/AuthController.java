package com.whereslist.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.dto.LoginRequestDTO;
import com.whereslist.api.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api")
public class AuthController {
	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@GetMapping("/auth/authentication/current-username")
	public String getUsername(@AuthenticationPrincipal UserDetails userDetails) {
		return userDetails.getUsername();
	}

	@GetMapping("/public/authentication/is-auth")
	public boolean isAuthenticated() {
		return authService.isAuthenticated();
	}

	@GetMapping("/public/authentication/is-account-security-detail")
	public boolean isAccountSecurityDetail(HttpSession httpSession) {
		return authService.isAccountSecurityDetail(httpSession);
	}

	@GetMapping("/public/authentication/is-valid-session")
	public boolean isValidSession(HttpSession httpSession) {
		return authService.isValidSession(httpSession);
	}

	@PostMapping("/public/authentication/login")
	public ResponseEntity<Void> login(HttpServletRequest request, @RequestBody LoginRequestDTO loginRequestDTO) {
		try {
			authService.login(request, loginRequestDTO);
		} catch (AuthenticationException authenticationException) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		return ResponseEntity.ok().build();
	}

	@GetMapping("/auth/authentication/logout-sessions")
	public ResponseEntity<Void> logoutSessions(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) {
		authService.logoutSessions(request, response, authentication);
		return ResponseEntity.ok().build();
	}

}
