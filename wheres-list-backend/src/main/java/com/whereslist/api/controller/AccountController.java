package com.whereslist.api.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.whereslist.api.dto.AccountAuthenticatedResponseDTO;
import com.whereslist.api.dto.mapper.AccountAuthenticatedResponseMapper;
import com.whereslist.api.dto.mapper.AccountLoginRequestMapper;
import com.whereslist.api.dto.mapper.AccountRegisterRequestMapper;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Account;
import com.whereslist.api.service.AccountService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class AccountController {
	private final AccountService accountService;
	private final AccountRegisterRequestMapper accountRegisterRequestMapper;
	private final AccountLoginRequestMapper accountLoginRequestMapper;
	private final AccountAuthenticatedResponseMapper accountAuthenticatedResponseMapper;
	@Autowired
	private AuthenticationManager authenticationManager;

	public AccountController(AccountService accountService, AccountRegisterRequestMapper accountRegisterRequestMapper,
			AccountLoginRequestMapper accountLoginRequestMapper,
			AccountAuthenticatedResponseMapper accountAuthenticatedResponseMapper) {
		this.accountService = accountService;
		this.accountRegisterRequestMapper = accountRegisterRequestMapper;
		this.accountLoginRequestMapper = accountLoginRequestMapper;
		this.accountAuthenticatedResponseMapper = accountAuthenticatedResponseMapper;
	}

	@GetMapping("/auth/account/user")
	public AccountAuthenticatedResponseDTO getAuthenticatedUserByUsername() {
		return accountService.findByUsername().map(accountAuthenticatedResponseMapper::toDTO)
				.orElseThrow(() -> new RecordNotFoundException("User"));
	}

	@PostMapping("/public/account/register")
	public ResponseEntity<String> create(@RequestBody @Valid Account account) {
		try {
			accountService.register(accountRegisterRequestMapper.toDTO(account));
		} catch (Exception exception) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Access forbidden.");
		}
		return ResponseEntity.ok("Access authorized.");
	}

	@PostMapping("/public/account/login")
	public ResponseEntity<String> login(@RequestBody @Valid Account account) {
		try {
			accountService.login(accountLoginRequestMapper.toDTO(account), authenticationManager);
		} catch (AuthenticationException authenticationException) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Access forbidden.");
		}
		return ResponseEntity.ok("Access authorized.");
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

	/*
	 * @PatchMapping("/auth/account/user/edit/username") public
	 * ResponseEntity<Account> updateUsername(@RequestBody @Valid Account account) {
	 * return accountService.updateUsername(account.getUsername())
	 * .map(recordUpdated -> ResponseEntity.ok().body(recordUpdated))
	 * .orElse(ResponseEntity.notFound().build()); }
	 * 
	 * @PatchMapping("/auth/account/user/edit/password") public
	 * ResponseEntity<Account> updatePassword(@RequestBody @Valid Account account) {
	 * return accountService.updatePassword(account.getPassword())
	 * .map(recordUpdated -> ResponseEntity.ok().body(recordUpdated))
	 * .orElse(ResponseEntity.notFound().build()); }
	 * 
	 * @PatchMapping("/auth/account/user/edit") public ResponseEntity<Account>
	 * updateAccount(@RequestBody @Valid Account account) { return
	 * accountService.updateAccount(account).map(recordUpdated ->
	 * ResponseEntity.ok().body(recordUpdated))
	 * .orElse(ResponseEntity.notFound().build()); }
	 */
	@DeleteMapping("/auth/account/user/delete")
	public ResponseEntity<Void> delete() {
		accountService.delete();
		return ResponseEntity.noContent().build();
	}

	/*
	 * @DeleteMapping("/auth/account/logout/{sessionId}") public
	 * ResponseEntity<String> removeSessionForAccountBySessionId(HttpServletRequest
	 * request) { accountService.removeSessionForAccountBySessionId(request); return
	 * ResponseEntity.ok("Session removed."); }
	 * 
	 * @PostMapping("/auth/account/logout") public String logout(HttpServletRequest
	 * request, HttpServletResponse response, Authentication authentication) { new
	 * SecurityContextLogoutHandler().logout(request, response, authentication);
	 * return "redirect:/login?logout"; }
	 */
}
