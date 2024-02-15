package com.whereslist.api.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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
import com.whereslist.api.dto.AccountSecurityDetailRequestDTO;
import com.whereslist.api.dto.AccountSecurityDetailResponseDTO;
import com.whereslist.api.dto.PasswordRequestDTO;
import com.whereslist.api.dto.mapper.AccountResponseMapper;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Account;
import com.whereslist.api.service.AccountService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class AccountController {
	private static final String SECURITY_DETAIL = "accountSecurityDetailResponseDTO";
	private static final String LOCATION = "Location";
	private final AccountService accountService;
	private final AccountResponseMapper accountResponseMapper;

	public AccountController(AccountService accountService, AccountResponseMapper accountResponseMapper) {
		this.accountService = accountService;
		this.accountResponseMapper = accountResponseMapper;
	}

	@GetMapping("/auth/accounts/current")
	public AccountResponseDTO getAccount() {
		return accountService.getAccount().map(accountResponseMapper::toDTO)
				.orElseThrow(() -> new RecordNotFoundException("User"));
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

	@PostMapping("/public/accounts/recover-password")
	public ResponseEntity<String> recoverPassword(
			@RequestBody AccountSecurityDetailRequestDTO accountSecurityDetailRequestDTO,
			RedirectAttributes redirectAttributes) {

		AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = (AccountSecurityDetailResponseDTO) redirectAttributes
				.getFlashAttributes().get(SECURITY_DETAIL);

		if (accountSecurityDetailResponseDTO == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}

		if (!accountService.questionsValidation(accountSecurityDetailRequestDTO, accountSecurityDetailResponseDTO)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		redirectAttributes.addFlashAttribute(SECURITY_DETAIL, accountSecurityDetailResponseDTO);

		return ResponseEntity.status(HttpStatus.FOUND)
				.header(LOCATION, "/api/public/accounts/recover-password/new-password").build();
	}

	@PostMapping("/public/accounts/recover-password/new-password")
	public ResponseEntity<Void> updatePassword(@Valid PasswordRequestDTO password,
			RedirectAttributes redirectAttributes) {

		AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = (AccountSecurityDetailResponseDTO) redirectAttributes
				.getFlashAttributes().get(SECURITY_DETAIL);

		if (accountSecurityDetailResponseDTO == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}

		accountService.updatePassword(accountSecurityDetailResponseDTO.username(), password);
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
