package com.whereslist.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.dto.AccountRegisterRequestDTO;
import com.whereslist.api.model.Account;
import com.whereslist.api.service.AccountService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class AccountController {
	private final AccountService accountService;

	public AccountController(AccountService accountService) {
		this.accountService = accountService;
	}

	@PostMapping("/public/register")
	public <T> ResponseEntity<T> register(@RequestBody @Valid Account account) {

		AccountRegisterRequestDTO newUser = new AccountRegisterRequestDTO(account.getUsername(), account.getPassword(),
				account.getEmail(), account.getRole());

		accountService.register(newUser);

		return ResponseEntity.ok().build();
	}

	/*
	 * @PostMapping("/login") public ResponseEntity login(@RequestBody @Valid
	 * AuthenticationDTO data) { var usernamePassword = new
	 * UsernamePasswordAuthenticationToken(data.login(), data.password()); var auth
	 * = this.authenticationManager.authenticate(usernamePassword);
	 * 
	 * var token = tokenService.generateToken((User) auth.getPrincipal());
	 * 
	 * return ResponseEntity.ok(new LoginResponseDTO(token)); }
	 */

}
