package com.whereslist.api.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.whereslist.api.dto.AccountCreateRequestDTO;
import com.whereslist.api.dto.AccountResponseDTO;
import com.whereslist.api.dto.LoginRequestDTO;
import com.whereslist.api.dto.PasswordRequestDTO;
import com.whereslist.api.dto.SecurityInfoRequestDTO;
import com.whereslist.api.dto.SecurityInfoResponseDTO;
import com.whereslist.api.dto.mapper.AccountResponseMapper;
import com.whereslist.api.dto.mapper.SecurityInfoResponseMapper;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Account;
import com.whereslist.api.service.AccountService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class AccountController {
	private static final String SECURITY_INFO = "securityInfoResponseDTO";
	private static final String LOCATION = "Location";
	private final AccountService accountService;
	private final SecurityInfoResponseMapper securityInfoResponseMapper;
	private final AccountResponseMapper accountResponseMapper;
	@Autowired
	private AuthenticationManager authenticationManager;

	public AccountController(AccountService accountService, SecurityInfoResponseMapper securityInfoResponseMapper,
			AccountResponseMapper accountResponseMapper) {
		this.accountService = accountService;
		this.securityInfoResponseMapper = securityInfoResponseMapper;
		this.accountResponseMapper = accountResponseMapper;
	}

	@GetMapping("/auth/accounts/current")
	public AccountResponseDTO getAuthenticatedAccount() {
		return accountService.getAuthenticatedAccount().map(accountResponseMapper::toDTO)
				.orElseThrow(() -> new RecordNotFoundException("User"));
	}

	@PostMapping("/public/accounts/check-session")
	public boolean isAuthenticated(HttpServletRequest request) {
		return accountService.isAuthenticated(request);
	}

	@PostMapping("/public/accounts")
	public ResponseEntity<Void> create(@RequestBody AccountCreateRequestDTO accountCreateRequestDTO) {
		try {
			accountService.create(accountCreateRequestDTO);
		} catch (Exception exception) {
			exception.printStackTrace();
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		return ResponseEntity.ok().build();
	}

	@PostMapping("/public/accounts/login")
	public ResponseEntity<Void> login(@RequestBody LoginRequestDTO loginRequestDTO) {
		try {
			accountService.login(loginRequestDTO, authenticationManager);
		} catch (AuthenticationException authenticationException) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		return ResponseEntity.ok().build();
	}

	@PostMapping("/auth/accounts/logout-current")
	public String logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
		accountService.logout(request, response, authentication);
		return "redirect:/api/public/accounts/login?logout";
	}

	@GetMapping("/auth/accounts/logout-all-sessions")
	public ResponseEntity<Void> logoutAllSessions(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) {
		accountService.logoutAllSessionsForAccount(request, response, authentication);
		return ResponseEntity.ok().build();
	}

	@PostMapping("/public/accounts/find-account")
	public String findSecurityInfoByUsername(@RequestBody String username, RedirectAttributes redirectAttributes) {

		SecurityInfoResponseDTO securityInfoResponseDTO = securityInfoResponseMapper.toDTO(accountService
				.findAccountByUsername(username).orElseThrow(() -> new RecordNotFoundException(username)));

		redirectAttributes.addFlashAttribute(SECURITY_INFO, securityInfoResponseDTO);
		return "redirect:/public/accounts/recover-password";
	}

	@PostMapping("/public/accounts/recover-password")
	public ResponseEntity<String> recoverPassword(@RequestBody SecurityInfoRequestDTO securityInfoRequestDTO,
			RedirectAttributes redirectAttributes) {

		SecurityInfoResponseDTO securityInfoResponseDTO = (SecurityInfoResponseDTO) redirectAttributes
				.getFlashAttributes().get(SECURITY_INFO);

		if (securityInfoResponseDTO == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}

		if (!accountService.sixQuestionsValidation(securityInfoRequestDTO, securityInfoResponseDTO)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		redirectAttributes.addFlashAttribute(SECURITY_INFO, securityInfoResponseDTO);

		return ResponseEntity.status(HttpStatus.FOUND)
				.header(LOCATION, "/public/accounts/recover-password/new-password").build();
	}

	@PostMapping("/public/accounts/recover-password/new-password")
	public ResponseEntity<Void> updatePassword(@Valid PasswordRequestDTO password,
			RedirectAttributes redirectAttributes) {

		SecurityInfoResponseDTO securityInfoResponseDTO = (SecurityInfoResponseDTO) redirectAttributes
				.getFlashAttributes().get(SECURITY_INFO);

		if (securityInfoResponseDTO == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}

		accountService.updatePassword(securityInfoResponseDTO.username(), password);
		return ResponseEntity.noContent().build();
	}

	@PatchMapping("/auth/accounts/current")
	public ResponseEntity<Account> patch(@RequestBody Map<String, Object> updates) {
		Account updatedAccount = accountService.updateAccount(updates);
		if (updatedAccount != null) {
			return ResponseEntity.ok(updatedAccount);
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	@DeleteMapping("/auth/accounts/current")
	public ResponseEntity<Void> delete(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) {
		accountService.delete(request, response, authentication);
		response.setStatus(HttpServletResponse.SC_FOUND);
		response.setHeader(LOCATION, "/api/auth/accounts/logout");
		return ResponseEntity.noContent().build();
	}

}
