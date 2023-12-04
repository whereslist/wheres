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
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.dto.AccountAnswerSphinxRequestDTO;
import com.whereslist.api.dto.AccountCreateRequestDTO;
import com.whereslist.api.dto.AccountHolderSecurityInformationResponseDTO;
import com.whereslist.api.dto.AccountLoginRequestDTO;
import com.whereslist.api.exception.ElementNotFoundException;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Account;
import com.whereslist.api.repository.AccountRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;

@Validated
@Service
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

	public Optional<Account> findAccountByUsername(String username) {
		return accountRepository.findByUsername(username);
	}

	public Optional<Account> findAuthenticatedAccount() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String username = ((UserDetails) authentication.getPrincipal()).getUsername();
		return accountRepository.findByUsername(username);
	}

	public String findUsernameOfAuthenticatedAccount() {
		Account account = findAuthenticatedAccount().orElseThrow(() -> new RecordNotFoundException("User"));
		return account.getUsername();
	}

	public Long findAccountIdOfAuthenticatedAccount() {
		Account account = findAuthenticatedAccount().orElseThrow(() -> new RecordNotFoundException("User"));
		return account.getId();
	}

	@Transactional
	public void create(AccountCreateRequestDTO accountCreateRequestDTO) {
		Account account = new Account();
		account.setUsername(accountCreateRequestDTO.username());
		account.setPassword(passwordEncoder.encode(accountCreateRequestDTO.password()));
		account.getHolderInformation().setName(accountCreateRequestDTO.name());
		account.getHolderInformation().setSurname(accountCreateRequestDTO.surname());
		account.getHolderInformation().setEmail(accountCreateRequestDTO.email());
		account.getHolderInformation().setNationality(accountCreateRequestDTO.nationality());
		account.getHolderInformation().getSecurityInformation().setDateOfBirth(accountCreateRequestDTO.dateOfBirth());
		account.getHolderInformation().getSecurityInformation().setFiliation(accountCreateRequestDTO.filiation());
		account.getHolderInformation().getSecurityInformation().setPlaceOfBirth(accountCreateRequestDTO.placeOfBirth());
		account.getHolderInformation().getSecurityInformation()
				.setSecurityQuestionOne(accountCreateRequestDTO.securityQuestionOne());
		account.getHolderInformation().getSecurityInformation()
				.setSecurityQuestionTwo(accountCreateRequestDTO.securityQuestionTwo());
		account.setAccountNonExpired(true);
		account.setAccountNonLocked(true);
		account.setEnabled(false);
		account.setRole(accountCreateRequestDTO.role());
		accountRepository.save(account);
	}

	public void updatePassword(String username, String newPassword) {
		Account account = findAccountByUsername(username).orElseThrow(() -> new RecordNotFoundException(username));
		account.setPassword(passwordEncoder.encode(newPassword));
	}

	public boolean sphinixRiddle(String option,
			AccountHolderSecurityInformationResponseDTO securityInformationResponseDTO,
			AccountAnswerSphinxRequestDTO accountAnswerSphinxRequestDTO) {

		if (!passwordEncoder.matches(securityInformationResponseDTO.answerOne(),
				passwordEncoder.encode(accountAnswerSphinxRequestDTO.answerOne()))) {
			return false;
		}
		if (option.equals("two") && !passwordEncoder.matches(securityInformationResponseDTO.answerTwo(),
				passwordEncoder.encode(accountAnswerSphinxRequestDTO.answerTwo()))) {
			return false;
		}
		return true;

	}

	public boolean sphinixDateOfBirth(LocalDate dateOfBirth,
			AccountHolderSecurityInformationResponseDTO securityInformationResponseDTO) {

		return dateOfBirth.isEqual(securityInformationResponseDTO.dateOfBirth());
	}

	public boolean sphinixFiliation(String filiation,
			AccountHolderSecurityInformationResponseDTO securityInformationResponseDTO) {

		return filiation.equals(securityInformationResponseDTO.filiation());
	}

	public boolean sphinixPlaceOfBirth(String placeOfBirth,
			AccountHolderSecurityInformationResponseDTO securityInformationResponseDTO) {

		return placeOfBirth.equals(securityInformationResponseDTO.placeOfBirth());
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

	public void removeAllSessionsForAccount(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) {

		String username = findUsernameOfAuthenticatedAccount();

		this.redisIndexedSessionRepository.findByPrincipalName(username).keySet()
				.forEach(redisIndexedSessionRepository::deleteById);

		/*
		 * SpringSessionBackedSessionRegistry<? extends Session> sessionRegistry = new
		 * SpringSessionBackedSessionRegistry<>( sessionRepository);
		 * 
		 * listAllSessionsForAccount() .forEach(session ->
		 * sessionRegistry.getSessionInformation(session.getId()).expireNow());
		 */

		logout(request, response, authentication);
	}

	@Transactional
	public Account updateAccount(Map<String, Object> updates) {
		Long accountId = findAccountIdOfAuthenticatedAccount();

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
				account.getHolderInformation().setName((String) value);
				break;
			case "surname":
				account.getHolderInformation().setSurname((String) value);
				break;
			case "email":
				account.getHolderInformation().setEmail((String) value);
				break;
			case "nationality":
				account.getHolderInformation().setNationality((String) value);
				break;
			case "dateOfBirth":
				account.getHolderInformation().getSecurityInformation().setDateOfBirth((LocalDate) value);
				break;
			case "filiation":
				account.getHolderInformation().getSecurityInformation().setFiliation((String) value);
				break;
			case "placeOfBirth":
				account.getHolderInformation().getSecurityInformation().setPlaceOfBirth((String) value);
				break;
			default:
				throw new ElementNotFoundException(key);
			}
		});

		return accountRepository.save(account);
	}

	@Transactional
	public void delete(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
		Account account = findAuthenticatedAccount().orElseThrow(() -> new RecordNotFoundException("User"));
		accountRepository.delete(account);
		removeAllSessionsForAccount(request, response, authentication);
	}

}
