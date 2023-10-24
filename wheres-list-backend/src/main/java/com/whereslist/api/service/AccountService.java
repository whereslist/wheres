package com.whereslist.api.service;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.dto.AccountLoginRequestDTO;
import com.whereslist.api.dto.AccountRegisterRequestDTO;
import com.whereslist.api.exception.ElementNotFoundException;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Account;
import com.whereslist.api.repository.AccountRepository;

import jakarta.transaction.Transactional;

@Validated
@Service
@Transactional
public class AccountService implements UserDetailsService {
	private final AccountRepository accountRepository;
	private final PasswordEncoder passwordEncoder;
	@Autowired
	public FindByIndexNameSessionRepository<? extends Session> findByIndexNameSessionRepository;

	public AccountService(AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
		this.accountRepository = accountRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Account account = accountRepository.findByUsername(username)
				.orElseThrow(() -> new RecordNotFoundException(username));
		return new User(account.getUsername(), account.getPassword(), account.getAuthorities());
	}

	public Optional<Account> findByUsername() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String username = ((UserDetails) authentication.getPrincipal()).getUsername();
		return accountRepository.findByUsername(username);
	}

	public Long findAccountIdByUsername() {
		Account account = findByUsername().orElseThrow(() -> new RecordNotFoundException("User"));
		return account.getId();
	}

	public void register(AccountRegisterRequestDTO accountRegisterRequestDTO) {
		Account account = new Account();
		account.setUsername(accountRegisterRequestDTO.username());
		account.setPassword(passwordEncoder.encode(accountRegisterRequestDTO.password()));
		account.setName(accountRegisterRequestDTO.name());
		account.setSurname(accountRegisterRequestDTO.surname());
		account.setEmail(accountRegisterRequestDTO.email());
		account.setDateOfBirth(accountRegisterRequestDTO.dateOfBirth());
		account.setCountryOfOrigin(accountRegisterRequestDTO.countryOfOrigin());
		account.setAccountNonExpired(true);
		account.setAccountNonLocked(true);
		account.setEnabled(false);
		account.setRole(accountRegisterRequestDTO.role());
		accountRepository.save(account);
	}

	public void login(AccountLoginRequestDTO accountLoginRequestDTO, AuthenticationManager authenticationManager) {
		Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
				accountLoginRequestDTO.username(), accountLoginRequestDTO.password()));
		SecurityContextHolder.getContext().setAuthentication(authentication);
	}
	/*
	 * public Optional<Account> updateUsername(String username) { Long accountId =
	 * findAccountIdByUsername();
	 * 
	 * return accountRepository.findById(accountId).map(existingAccount -> { Account
	 * updatedAccount = new Account(); updatedAccount.setId(accountId);
	 * existingAccount.setUsername(username); return
	 * accountRepository.save(existingAccount); }); }
	 * 
	 * public Optional<Account> updatePassword(String password) { Long accountId =
	 * findAccountIdByUsername();
	 * 
	 * return accountRepository.findById(accountId).map(existingAccount -> {
	 * existingAccount.setPassword(passwordEncoder.encode(password)); return
	 * accountRepository.save(existingAccount); }); }
	 */
	
	@Transactional
	public Account updateAccount(Map<String, Object> updates) {
		Long accountId = findAccountIdByUsername();

		Account account = accountRepository.findById(accountId)
				.orElseThrow(() -> new RecordNotFoundException(accountId));

		updates.forEach((key, value) -> {
			switch (key) {
			case "username":
				account.setUsername((String) value);
				break;
			case "password":
				account.setPassword(passwordEncoder.encode((String) value));
				break;
			case "name":
				account.setName((String) value);
				break;
			case "surname":
				account.setSurname((String) value);
				break;
			case "email":
				account.setEmail((String) value);
				break;
			case "dateOfBirth":
				account.setDateOfBirth((LocalDate) value);
				break;
			case "countryOfOrigin":
				account.setCountryOfOrigin((String) value);
				break;
			default:
				throw new ElementNotFoundException(key);
			}
		});

		return accountRepository.save(account);
	}

	@Transactional
	public void delete() {
		Account account = findByUsername().orElseThrow(() -> new RecordNotFoundException("User"));
		accountRepository.delete(account);
	}

	/*
	 * public Collection<? extends Session> listSessionsForAccount(Principal
	 * principal) { return
	 * sessions.findByPrincipalName(principal.getName()).values(); }
	 * 
	 * public void removeSessionForAccountBySessionId(Principal principal, String
	 * sessionId) { Set<String> usersSessionIds =
	 * sessions.findByPrincipalName(principal.getName()).keySet(); if
	 * (usersSessionIds.contains(sessionId)) { sessions.deleteById(sessionId); } }
	 */
}
