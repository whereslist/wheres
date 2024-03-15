package com.whereslist.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.dto.AccountSecurityDetailRequestDTO;
import com.whereslist.api.dto.AccountSecurityDetailResponseDTO;
import com.whereslist.api.dto.PasswordRequestDTO;
import com.whereslist.api.dto.mapper.AccountSecurityDetailResponseMapper;
import com.whereslist.api.exception.AccessForbiddenException;
import com.whereslist.api.exception.ArgumentNullException;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.service.AccountSecurityDetailService;
import com.whereslist.api.service.AccountService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api")
public class AccountSecurityDetailController {
	private static final String SECURITY_DETAIL = "accountSecurityDetailResponseDTO";
	private final AccountService accountService;
	private final AccountSecurityDetailService accountSecurityDetailService;
	private final AccountSecurityDetailResponseMapper accountSecurityDetailResponseMapper;

	public AccountSecurityDetailController(AccountService accountService,
			AccountSecurityDetailService accountSecurityDetailService,
			AccountSecurityDetailResponseMapper accountSecurityDetailResponseMapper) {
		this.accountService = accountService;
		this.accountSecurityDetailService = accountSecurityDetailService;
		this.accountSecurityDetailResponseMapper = accountSecurityDetailResponseMapper;
	}

	@PostMapping("/public/account-security-details")
	public String findSecurityDetailsByUsername(@RequestBody @NotBlank String username, HttpSession session) {

		AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = accountSecurityDetailResponseMapper
				.toDTO(accountService.findAccountByUsername(username)
						.orElseThrow(() -> new RecordNotFoundException(username)));

		session.setAttribute(SECURITY_DETAIL, accountSecurityDetailResponseDTO);
		return "redirect:/api/public/account-security-details/questions-validation";
	}

	@PostMapping("/public/account-security-details/questions-validation")
	public String questionsValidation(@RequestBody AccountSecurityDetailRequestDTO accountSecurityDetailRequestDTO,
			HttpSession session) {

		AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = (AccountSecurityDetailResponseDTO) session
				.getAttribute(SECURITY_DETAIL);

		if (accountSecurityDetailResponseDTO == null) {
			throw new ArgumentNullException("Response");
		}

		if (!accountSecurityDetailService.questionsValidation(accountSecurityDetailRequestDTO,
				accountSecurityDetailResponseDTO)) {
			session.removeAttribute(SECURITY_DETAIL);
			throw new AccessForbiddenException();
		}

		session.setAttribute(SECURITY_DETAIL, accountSecurityDetailResponseDTO);
		return "redirect:/api/public/account-security-details/change-password";
	}

	@PostMapping("/public/account-security-details/change-password")
	public ResponseEntity<Void> changePassword(@RequestBody @Valid PasswordRequestDTO password, HttpSession session) {

		AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = (AccountSecurityDetailResponseDTO) session
				.getAttribute(SECURITY_DETAIL);

		if (accountSecurityDetailResponseDTO == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}

		accountService.changePassword(accountSecurityDetailResponseDTO.username(), password);
		return ResponseEntity.noContent().build();
	}

}
