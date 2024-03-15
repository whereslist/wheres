package com.whereslist.api.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.dto.AccountCreateRequestDTO;
import com.whereslist.api.dto.AccountResponseDTO;
import com.whereslist.api.dto.CountryIDNumberDTO;
import com.whereslist.api.dto.DateOfBirthRequestDTO;
import com.whereslist.api.dto.PasswordRequestDTO;
import com.whereslist.api.dto.PinCodeRequestDTO;
import com.whereslist.api.dto.UsernameRequestDTO;
import com.whereslist.api.dto.mapper.AccountResponseMapper;
import com.whereslist.api.exception.ElementAlreadyPresentException;
import com.whereslist.api.exception.ElementNotFoundException;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.service.AccountService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api")
public class AccountController {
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

	@GetMapping("/public/accounts/{username}")
	public boolean isUsernameExists(@PathVariable @NotBlank String username) {
		return accountService.findAccountByUsername(username).isPresent();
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

	@PatchMapping("/auth/accounts/current/patch-username")
	public ResponseEntity<Void> patchUsername(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication, @RequestBody @Valid UsernameRequestDTO usernameRequestDTO) {
		try {
			accountService.updateUsername(request, response, authentication, usernameRequestDTO);
			return ResponseEntity.ok().build();
		} catch (RecordNotFoundException e) {
			return ResponseEntity.notFound().build();
		} catch (ElementAlreadyPresentException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}
	}

	@PatchMapping("/auth/accounts/current/patch-password")
	public ResponseEntity<Void> patchPassword(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication, @RequestBody PasswordRequestDTO passwordRequestDTO) {
		try {
			accountService.updatePassword(request, response, authentication, passwordRequestDTO.password());
			return ResponseEntity.ok().build();
		} catch (RecordNotFoundException e) {
			return ResponseEntity.notFound().build();
		}
	}

	@PatchMapping("/auth/accounts/current/patch-basic-information")
	public ResponseEntity<Void> patchBasicInformation(@RequestBody Map<String, Object> updates) {
		try {
			accountService.updateBasicInfo(updates);
			return ResponseEntity.ok().build();
		} catch (RecordNotFoundException e) {
			return ResponseEntity.notFound().build();
		} catch (ElementNotFoundException e) {
			return ResponseEntity.badRequest().build();
		}
	}

	@PatchMapping("/auth/accounts/current/security-information/patch-country-id-number")
	public ResponseEntity<Void> patchCountryIDNumber(@RequestBody CountryIDNumberDTO countryIDnumberDTO) {
		try {
			accountService.updateCountryIDNumber(countryIDnumberDTO.countryIDNumber());
			return ResponseEntity.ok().build();
		} catch (RecordNotFoundException e) {
			return ResponseEntity.notFound().build();
		}
	}

	@PatchMapping("/auth/accounts/current/security-information/patch-date-of-birth")
	public ResponseEntity<Void> patchDateOfBirth(@RequestBody DateOfBirthRequestDTO dateOfBirthRequestDTO) {
		try {
			accountService.updateDateOfBirth(dateOfBirthRequestDTO.dateOfBirth());
			return ResponseEntity.ok().build();
		} catch (RecordNotFoundException e) {
			return ResponseEntity.notFound().build();
		}
	}

	@PatchMapping("/auth/accounts/current/security-information/patch-pin-code")
	public ResponseEntity<Void> patchPinCode(@RequestBody PinCodeRequestDTO pinCodeRequestDTO) {
		try {
			accountService.updatePinCode(pinCodeRequestDTO.pinCode());
			return ResponseEntity.ok().build();
		} catch (RecordNotFoundException e) {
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
