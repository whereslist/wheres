package com.whereslist.api.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.whereslist.api.dto.AccountSecurityDetailResponseDTO;
import com.whereslist.api.dto.mapper.AccountSecurityDetailResponseMapper;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.service.AccountService;

@RestController
@RequestMapping("/api")
public class AccountSecurityDetailController {
	private final AccountService accountService;
	private final AccountSecurityDetailResponseMapper accountSecurityDetailResponseMapper;

	public AccountSecurityDetailController(AccountService accountService,
			AccountSecurityDetailResponseMapper accountSecurityDetailResponseMapper) {
		this.accountService = accountService;
		this.accountSecurityDetailResponseMapper = accountSecurityDetailResponseMapper;
	}

	@PostMapping("/public/account-security-details")
	public String findSecurityDetailsByUsername(@RequestBody String username, RedirectAttributes redirectAttributes) {

		AccountSecurityDetailResponseDTO accountSecurityDetailResponseDTO = accountSecurityDetailResponseMapper
				.toDTO(accountService.findAccountByUsername(username)
						.orElseThrow(() -> new RecordNotFoundException(username)));

		redirectAttributes.addFlashAttribute("accountSecurityDetailResponseDTO", accountSecurityDetailResponseDTO);
		return "redirect:/api/public/accounts/recover-password";
	}

}
