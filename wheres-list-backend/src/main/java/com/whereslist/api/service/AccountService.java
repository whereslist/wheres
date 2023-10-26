package com.whereslist.api.service;

import java.time.LocalDate;
import java.util.Collection;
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
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.session.data.redis.RedisIndexedSessionRepository;
import org.springframework.session.security.SpringSessionBackedSessionRegistry;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.dto.AccountLoginRequestDTO;
import com.whereslist.api.dto.AccountRegisterRequestDTO;
import com.whereslist.api.exception.ElementNotFoundException;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Account;
import com.whereslist.api.repository.AccountRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;

@Validated
@Service
@Transactional
public class AccountService implements UserDetailsService {
	private final AccountRepository accountRepository;
	private final PasswordEncoder passwordEncoder;
	@Autowired
	public FindByIndexNameSessionRepository<? extends Session> sessionRepository;
	@Autowired
	private RedisIndexedSessionRepository redisIndexedSessionRepository;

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

	public String findUsernameOfAuthenticatedAccount() {
		Account account = findByUsername().orElseThrow(() -> new RecordNotFoundException("User"));
		return account.getUsername();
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

	public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
		new SecurityContextLogoutHandler().logout(request, response, authentication);
	}

	public Collection<? extends Session> listAllSessionsForAccount() {
		String username = findUsernameOfAuthenticatedAccount();
		return sessionRepository.findByPrincipalName(username).values();
	}

	public void removeAllSessionsForAccountBySessionId(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) {
		/*
		 * String username = findUsernameOfAuthenticatedAccount();
		 */
		SpringSessionBackedSessionRegistry<? extends Session> sessionRegistry = new SpringSessionBackedSessionRegistry<>(
				sessionRepository);

		listAllSessionsForAccount().forEach((session) -> {
			sessionRegistry.getSessionInformation(session.getId()).expireNow();
		});

		/*
		 * this.redisIndexedSessionRepository.findByPrincipalName(username).keySet()
		 * .forEach(redisIndexedSessionRepository::deleteById);
		 */
		logout(request, response, authentication);
	}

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
	public void delete(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
		Account account = findByUsername().orElseThrow(() -> new RecordNotFoundException("User"));
		accountRepository.delete(account);
		removeAllSessionsForAccountBySessionId(request, response, authentication);
	}

}
