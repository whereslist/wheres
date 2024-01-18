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

import com.whereslist.api.dto.AccountCreateRequestDTO;
import com.whereslist.api.dto.LoginRequestDTO;
import com.whereslist.api.dto.SecurityInfoResponseDTO;
import com.whereslist.api.dto.PasswordRequestDTO;
import com.whereslist.api.dto.SecurityInfoRequestDTO;
import com.whereslist.api.dto.mapper.AccountCreateRequestMapper;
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
	@Autowired
	public FindByIndexNameSessionRepository<? extends Session> sessionRepository;
	@Autowired
	private RedisIndexedSessionRepository redisIndexedSessionRepository;
	private final AccountCreateRequestMapper accountCreateRequestMapper;
	private final PasswordEncoder passwordEncoder;

	public AccountService(AccountRepository accountRepository, AccountCreateRequestMapper accountCreateRequestMapper,
			PasswordEncoder passwordEncoder) {
		this.accountRepository = accountRepository;
		this.accountCreateRequestMapper = accountCreateRequestMapper;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Account account = accountRepository.findByUsername(username)
				.orElseThrow(() -> new RecordNotFoundException(username));
		return new User(account.getUsername(), account.getPassword(), account.getAuthorities());
	}

	public Optional<Account> getAuthenticatedAccount() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String username = ((UserDetails) authentication.getPrincipal()).getUsername();
		return accountRepository.findByUsername(username);
	}

	public String getUsername() {
		return getAuthenticatedAccount().orElseThrow(() -> new RecordNotFoundException("User")).getUsername();
	}

	public Long getAccountId() {
		return getAuthenticatedAccount().orElseThrow(() -> new RecordNotFoundException("User")).getId();
	}

	public Optional<Account> findAccountByUsername(String username) {
		return accountRepository.findByUsername(username);
	}

	@Transactional
	public void create(AccountCreateRequestDTO accountCreateRequestDTO) {

		Account account = accountCreateRequestMapper.toAccount(accountCreateRequestDTO);

		// account.setUsername(accountCreateRequestDTO.username());
		account.setPassword(passwordEncoder.encode(accountCreateRequestDTO.password()));
		// account.setName(accountCreateRequestDTO.name());
		// account.setSurname(accountCreateRequestDTO.surname());
		// account.setEmail(accountCreateRequestDTO.email());
		// account.getSecurityInfo().setDateOfBirth(accountCreateRequestDTO.dateOfBirth());
		// account.getSecurityInfo().setNationality(accountCreateRequestDTO.nationality());
		account.getSecurityInfo().setCountryIDNumber(passwordEncoder.encode(accountCreateRequestDTO.countryIDNumber()));
		account.getSecurityInfo().setFiliation(passwordEncoder.encode(accountCreateRequestDTO.filiation()));
		account.getSecurityInfo().setPlaceOfBirth(passwordEncoder.encode(accountCreateRequestDTO.placeOfBirth()));

		// account.getSecurityInfo().setSecurityQuestionOneId(accountCreateRequestDTO.securityQuestionOneId());
		account.getSecurityInfo().setAnswerOne(passwordEncoder.encode(accountCreateRequestDTO.answerOne()));
		// account.getSecurityInfo().setSecurityQuestionTwoId(accountCreateRequestDTO.securityQuestionTwoId());

		// account.setAccountNonExpired(true);
		// account.setAccountNonLocked(true);
		// account.setEnabled(false);
		// account.setRole(Role.ROLE_USER);
		accountRepository.save(account);
	}

	public void login(LoginRequestDTO loginRequestDTO, AuthenticationManager authenticationManager) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(loginRequestDTO.username(), loginRequestDTO.password()));
		SecurityContextHolder.getContext().setAuthentication(authentication);
	}

	public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
		new SecurityContextLogoutHandler().logout(request, response, authentication);
	}

	public Collection<? extends Session> listAllSessionsForAccount() {
		String username = getUsername();
		return sessionRepository.findByPrincipalName(username).values();
	}

	public void logoutAllSessionsForAccount(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) {

		String username = getUsername();

		this.redisIndexedSessionRepository.findByPrincipalName(username).keySet()
				.forEach(redisIndexedSessionRepository::deleteById);
		logout(request, response, authentication);
	}

	public boolean sixQuestionsValidation(SecurityInfoRequestDTO request, SecurityInfoResponseDTO response) {

		if (!request.dateOfBirth().isEqual(response.dateOfBirth())) {
			return false;
		}
		if (!request.nationality().equals(response.nationality())) {
			return false;
		}
		if (!passwordEncoder.matches(request.countryIDNumber(), response.countryIDNumber())) {
			return false;
		}
		if (!passwordEncoder.matches(request.filiation(), response.filiation())) {
			return false;
		}
		if (!passwordEncoder.matches(request.placeOfBirth(), response.placeOfBirth())) {
			return false;
		}
		if (!passwordEncoder.matches(request.answerOne(), response.answerOne())) {
			return false;
		}
		return true;
	}

	@Transactional
	public void updatePassword(String username, PasswordRequestDTO password) {
		Account account = findAccountByUsername(username).orElseThrow(() -> new RecordNotFoundException(username));
		account.setPassword(passwordEncoder.encode(password.password()));
		accountRepository.save(account);
	}

	@Transactional
	public Account updateAccount(Map<String, Object> updates) {
		Long accountId = getAccountId();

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
				account.getSecurityInfo().setDateOfBirth((LocalDate) value);
				break;
			case "nationality":
				account.getSecurityInfo().setNationality((String) value);
				break;
			case "countryIDNumber":
				account.getSecurityInfo().setCountryIDNumber((String) value);
				break;
			case "filiation":
				account.getSecurityInfo().setFiliation((String) value);
				break;
			case "placeOfBirth":
				account.getSecurityInfo().setPlaceOfBirth((String) value);
				break;
			default:
				throw new ElementNotFoundException(key);
			}
		});

		return accountRepository.save(account);
	}

	@Transactional
	public void delete(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
		Account account = getAuthenticatedAccount().orElseThrow(() -> new RecordNotFoundException("User"));
		accountRepository.delete(account);
		logoutAllSessionsForAccount(request, response, authentication);
	}
}
