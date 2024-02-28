package com.whereslist.api.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.whereslist.api.dto.AccountSecurityDetailRequestDTO;
import com.whereslist.api.dto.AccountSecurityDetailResponseDTO;
import com.whereslist.api.dto.PasswordRequestDTO;
import com.whereslist.api.dto.mapper.AccountSecurityDetailResponseMapper;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.service.AccountSecurityDetailService;
import com.whereslist.api.service.AccountService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api")
public class AccountSecurityDetailController {
	private static final String SECURITY_DETAIL = "accountSecurityDetailResponseDTO";
	private static final String LOCATION = "Location";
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
	public String findSecurityDetailsByUsername(@RequestBody @NotBlank String username, RedirectAttributes redirectAttributes) {

		AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = accountSecurityDetailResponseMapper
				.toDTO(accountService.findAccountByUsername(username)
						.orElseThrow(() -> new RecordNotFoundException(username)));

		redirectAttributes.addFlashAttribute("accountSecurityDetailResponseDTO", accountSecurityDetailResponseDTO);
		return "redirect:/api/account-security-details/questions-validation";
	}

	@PostMapping("/public/account-security-details/questions-validation")
	public ResponseEntity<String> questionsValidation(
			@RequestBody AccountSecurityDetailRequestDTO accountSecurityDetailRequestDTO,
			RedirectAttributes redirectAttributes) {

		AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = (AccountSecurityDetailResponseDTO) redirectAttributes
				.getFlashAttributes().get(SECURITY_DETAIL);

		if (accountSecurityDetailResponseDTO == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}

		if (!accountSecurityDetailService.questionsValidation(accountSecurityDetailRequestDTO, accountSecurityDetailResponseDTO)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		redirectAttributes.addFlashAttribute(SECURITY_DETAIL, accountSecurityDetailResponseDTO);

		return ResponseEntity.status(HttpStatus.FOUND)
				.header(LOCATION, "/api/public/account-security-details/recover-password").build();
	}

	@PostMapping("/public/account-security-details/change-password")
	public ResponseEntity<Void> changePassword(@Valid PasswordRequestDTO password,
			RedirectAttributes redirectAttributes) {

		AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = (AccountSecurityDetailResponseDTO) redirectAttributes
				.getFlashAttributes().get(SECURITY_DETAIL);

		if (accountSecurityDetailResponseDTO == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
		}

		accountService.updatePassword(accountSecurityDetailResponseDTO.username(), password);
		return ResponseEntity.noContent().build();
	}

}
