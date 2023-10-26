package com.whereslist.api.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.dto.AccountAuthenticatedResponseDTO;
import com.whereslist.api.dto.AccountLoginRequestDTO;
import com.whereslist.api.dto.mapper.AccountAuthenticatedResponseMapper;
import com.whereslist.api.dto.mapper.AccountRegisterRequestMapper;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Account;
import com.whereslist.api.service.AccountService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class AccountController {
	private final AccountService accountService;
	private final AccountRegisterRequestMapper accountRegisterRequestMapper;
	private final AccountAuthenticatedResponseMapper accountAuthenticatedResponseMapper;
	@Autowired
	private AuthenticationManager authenticationManager;

	public AccountController(AccountService accountService, AccountRegisterRequestMapper accountRegisterRequestMapper,
			AccountAuthenticatedResponseMapper accountAuthenticatedResponseMapper) {
		this.accountService = accountService;
		this.accountRegisterRequestMapper = accountRegisterRequestMapper;
		this.accountAuthenticatedResponseMapper = accountAuthenticatedResponseMapper;
	}

	@GetMapping("/auth/account/user/me")
	public AccountAuthenticatedResponseDTO findAuthenticatedUserByUsername() {
		return accountService.findByUsername().map(accountAuthenticatedResponseMapper::toDTO)
				.orElseThrow(() -> new RecordNotFoundException("User"));
	}

	@PostMapping("/public/account/user/register")
	public ResponseEntity<Void> create(@RequestBody @Valid Account account) {
		try {
			accountService.register(accountRegisterRequestMapper.toDTO(account));
		} catch (Exception exception) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		return ResponseEntity.ok().build();
	}

	@PostMapping("/public/account/user/login")
	public ResponseEntity<Void> login(@RequestBody @Valid AccountLoginRequestDTO accountLoginRequestDTO) {
		try {
			accountService.login(accountLoginRequestDTO, authenticationManager);
		} catch (AuthenticationException authenticationException) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		return ResponseEntity.ok().build();
	}

	@GetMapping("/auth/account/user/logoutall")
	public ResponseEntity<String> removeAllSessionsForAccount(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) {
		accountService.removeAllSessionsForAccountBySessionId(request, response, authentication);
		return ResponseEntity.ok("Session removed.");
	}

	@PostMapping("/auth/account/user/logoutme")
	public String logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
		accountService.logout(request, response, authentication);
		return "redirect:/api/public/account/user/login?logout";
	}

	@PatchMapping("/auth/account/user/edit")
	public ResponseEntity<Account> patch(@RequestBody Map<String, Object> updates) {
		Account updatedAccount = accountService.updateAccount(updates);
		if (updatedAccount != null) {
			return ResponseEntity.ok(updatedAccount);
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	@DeleteMapping("/auth/account/user/delete")
	public ResponseEntity<Void> delete(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) {
		accountService.delete(request, response, authentication);
		response.setStatus(HttpServletResponse.SC_FOUND);
		response.setHeader("Location", "/api/auth/account/logout");
		return ResponseEntity.noContent().build();
	}

}
