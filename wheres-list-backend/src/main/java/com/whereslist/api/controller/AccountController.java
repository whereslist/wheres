package com.whereslist.api.controller;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.whereslist.api.dto.AccountAnswerSphinxRequestDTO;
import com.whereslist.api.dto.AccountHolderSecurityInformationResponseDTO;
import com.whereslist.api.dto.AccountLoginRequestDTO;
import com.whereslist.api.dto.AccountResponseDTO;
import com.whereslist.api.dto.mapper.AccountCreateRequestMapper;
import com.whereslist.api.dto.mapper.AccountHolderSecurityInformationResponseMapper;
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
	private final AccountService accountService;
	private final AccountHolderSecurityInformationResponseMapper accountHolderSecurityInformationResponseMapper;
	private final AccountCreateRequestMapper accountCreateRequestMapper;
	private final AccountResponseMapper accountResponseMapper;
	@Autowired
	private AuthenticationManager authenticationManager;

	public AccountController(AccountService accountService,
			AccountHolderSecurityInformationResponseMapper accountHolderSecurityInformationResponseMapper,
			AccountCreateRequestMapper accountCreateRequestMapper, AccountResponseMapper accountResponseMapper) {
		this.accountService = accountService;
		this.accountHolderSecurityInformationResponseMapper = accountHolderSecurityInformationResponseMapper;
		this.accountCreateRequestMapper = accountCreateRequestMapper;
		this.accountResponseMapper = accountResponseMapper;
	}

	@GetMapping("/auth/accounts/current")
	public AccountResponseDTO findAuthenticatedAccount() {
		return accountService.findAuthenticatedAccount().map(accountResponseMapper::toDTO)
				.orElseThrow(() -> new RecordNotFoundException("User"));
	}

	@PostMapping("/public/accounts")
	public ResponseEntity<Void> create(@RequestBody @Valid Account account) {
		try {
			accountService.create(accountCreateRequestMapper.toDTO(account));
		} catch (Exception exception) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		return ResponseEntity.ok().build();
	}

	@PostMapping("/public/accounts/find-account")
	public String findAccountHolderSecurityInformationByUsername(@RequestParam String username,
			RedirectAttributes redirectAttributes) {
		AccountHolderSecurityInformationResponseDTO securityInformationResponseDTO = accountHolderSecurityInformationResponseMapper
				.toDTO(accountService.findAccountByUsername(username)
						.orElseThrow(() -> new RecordNotFoundException(username)));
		if (securityInformationResponseDTO != null) {
			redirectAttributes.addFlashAttribute("securityInformationResponseDTO", securityInformationResponseDTO);
			return "redirect:/public/accounts/sphinx";
		} else {
			return "redirect:/public/accounts/find-account";
		}
	}

	@PostMapping("/public/accounts/sphinx")
	public ResponseEntity<String> sphinx(@RequestBody String option,
			@ModelAttribute("accountHolderSecurityInformationDTO") AccountHolderSecurityInformationResponseDTO securityInformationResponseDTO,
			RedirectAttributes redirectAttributes) {
		redirectAttributes.addFlashAttribute("option", option);
		redirectAttributes.addFlashAttribute("securityInformationResponseDTO", securityInformationResponseDTO);

		if ("two".equals(option) && securityInformationResponseDTO.isTwoQuestionsEnabled()) {
			return ResponseEntity.status(HttpStatus.FOUND).header("Location", "/public/accounts/sphinx/riddle").build();
		}

		return ResponseEntity.status(HttpStatus.FOUND).header("Location", "/public/accounts/sphinx/step1").build();
	}

	@PostMapping("/public/accounts/sphinx/riddle")
	public ResponseEntity<String> sphinxRiddle(@RequestBody AccountAnswerSphinxRequestDTO accountAnswerSphinxRequestDTO,
			@ModelAttribute("option") String option,
			@ModelAttribute("securityInformationResponseDTO") AccountHolderSecurityInformationResponseDTO securityInformationResponseDTO,
			RedirectAttributes redirectAttributes) {

		redirectAttributes.addFlashAttribute("securityInformationResponseDTO", securityInformationResponseDTO);

		if (!accountService.sphinixRiddle(option, securityInformationResponseDTO, accountAnswerSphinxRequestDTO)) {
			return ResponseEntity.status(HttpStatus.FOUND).header("Location", "/public/accounts/sphinx/riddle").build();
		}

		return ResponseEntity.status(HttpStatus.FOUND).header("Location", "/public/accounts/sphinx/new-password")
				.build();
	}

	@PostMapping("/public/accounts/sphinx/step1")
	public ResponseEntity<String> sphinxDateOfBirth(@RequestBody LocalDate dateOfBirth,
			@ModelAttribute("securityInformationResponseDTO") AccountHolderSecurityInformationResponseDTO securityInformationResponseDTO,
			RedirectAttributes redirectAttributes) {

		redirectAttributes.addFlashAttribute("securityInformationResponseDTO", securityInformationResponseDTO);

		if (!accountService.sphinixDateOfBirth(dateOfBirth, securityInformationResponseDTO)) {
			return ResponseEntity.status(HttpStatus.FOUND).header("Location", "/public/accounts/sphinx/step1").build();
		}

		return ResponseEntity.status(HttpStatus.FOUND).header("Location", "/public/accounts/sphinx/step2").build();
	}

	@PostMapping("/public/accounts/sphinx/step2")
	public ResponseEntity<String> sphinxFiliation(@RequestBody String filiation,
			@ModelAttribute("securityInformationResponseDTO") AccountHolderSecurityInformationResponseDTO securityInformationResponseDTO,
			RedirectAttributes redirectAttributes) {
		redirectAttributes.addFlashAttribute("securityInformationResponseDTO", securityInformationResponseDTO);

		if (!accountService.sphinixFiliation(filiation, securityInformationResponseDTO)) {
			return ResponseEntity.status(HttpStatus.FOUND).header("Location", "/public/accounts/sphinx/step2").build();
		}

		return ResponseEntity.status(HttpStatus.FOUND).header("Location", "/public/accounts/sphinx/step3").build();
	}

	@PostMapping("/public/accounts/sphinx/step3")
	public ResponseEntity<String> sphinxPlaceOfBirth(@RequestBody String placeOfBirth,
			@ModelAttribute("securityInformationResponseDTO") AccountHolderSecurityInformationResponseDTO securityInformationResponseDTO,
			RedirectAttributes redirectAttributes) {

		redirectAttributes.addFlashAttribute("securityInformationResponseDTO", securityInformationResponseDTO);

		if (!accountService.sphinixPlaceOfBirth(placeOfBirth, securityInformationResponseDTO)) {
			return ResponseEntity.status(HttpStatus.FOUND).header("Location", "/public/accounts/sphinx/step3").build();
		}
		return ResponseEntity.status(HttpStatus.FOUND).header("Location", "/public/accounts/sphinx/riddle").build();
	}

	@PostMapping("/public/accounts/sphinx/new-password")
	public ResponseEntity<Void> updatePassword(String password,
			@ModelAttribute("securityInformationResponseDTO") AccountHolderSecurityInformationResponseDTO securityInformationResponseDTO) {
		accountService.updatePassword(securityInformationResponseDTO.username(), password);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/public/accounts/login")
	public ResponseEntity<Void> login(@RequestBody @Valid AccountLoginRequestDTO accountLoginRequestDTO) {
		try {
			accountService.login(accountLoginRequestDTO, authenticationManager);
		} catch (AuthenticationException authenticationException) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		return ResponseEntity.ok().build();
	}

	@GetMapping("/auth/accounts/logout-current-all-devices")
	public ResponseEntity<Void> removeAllSessionsForAccount(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) {
		accountService.removeAllSessionsForAccount(request, response, authentication);
		return ResponseEntity.ok().build();
	}

	@PostMapping("/auth/accounts/logout-current")
	public String logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
		accountService.logout(request, response, authentication);
		return "redirect:/api/public/accounts/login?logout";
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
		response.setHeader("Location", "/api/auth/accounts/logout");
		return ResponseEntity.noContent().build();
	}

}
