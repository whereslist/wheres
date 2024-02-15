package com.whereslist.api.service;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.dto.AccountCreateRequestDTO;
import com.whereslist.api.dto.AccountSecurityDetailRequestDTO;
import com.whereslist.api.dto.AccountSecurityDetailResponseDTO;
import com.whereslist.api.dto.PasswordRequestDTO;
import com.whereslist.api.dto.mapper.AccountCreateRequestMapper;
import com.whereslist.api.exception.ElementNotFoundException;
import com.whereslist.api.exception.RecordNotFoundException;
import com.whereslist.api.model.Account;
import com.whereslist.api.model.enumerator.Gender;
import com.whereslist.api.repository.AccountRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;

@Validated
@Service
public class AccountService {
	private final AccountRepository accountRepository;
	private final AccountCreateRequestMapper accountCreateRequestMapper;
	private final PasswordEncoder passwordEncoder;
	private final AuthService authService;

	public AccountService(AccountRepository accountRepository, AccountCreateRequestMapper accountCreateRequestMapper,
			PasswordEncoder passwordEncoder, AuthService authService) {
		this.accountRepository = accountRepository;
		this.accountCreateRequestMapper = accountCreateRequestMapper;
		this.passwordEncoder = passwordEncoder;
		this.authService = authService;
	}

	public Optional<Account> findAccountByUsername(String username) {
		return accountRepository.findByUsername(username);
	}

	public Optional<Account> getAccount() { /* see */
		String username = authService.getUsername();
		return accountRepository.findByUsername(username);
	}

	public Long getId() {
		return getAccount().orElseThrow(() -> new RecordNotFoundException("User")).getId();
	}

	@Transactional
	public void create(AccountCreateRequestDTO accountCreateRequestDTO) {
		Account account = accountCreateRequestMapper.toAccount(accountCreateRequestDTO, passwordEncoder);
		accountRepository.save(account);
	}

	@Transactional
	public Account updateAccount(Map<String, Object> updates) {
		Long accountId = getId();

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
			case "gender":
				account.setGender((Gender) value);
				break;
			case "countryIDNumber":
				account.getSecurityDetail().setCountryIDNumber((String) value);
				break;
			case "dateOfBirth":
				account.getSecurityDetail().setDateOfBirth((LocalDate) value);
				break;
			case "nationality":
				account.getSecurityDetail().setNationality((String) value);
				break;
			case "pinCode":
				account.getSecurityDetail().setPinCode(passwordEncoder.encode((String) value));
				break;
			default:
				throw new ElementNotFoundException(key);
			}
		});

		return accountRepository.save(account);
	}

	public boolean questionsValidation(AccountSecurityDetailRequestDTO request,
			AccountSecurityDetailResponseDTO response) {

		if (!request.dateOfBirth().isEqual(response.dateOfBirth())) {
			return false;
		}
		if (!request.nationality().equals(response.nationality())) {
			return false;
		}
		if (!passwordEncoder.matches(request.pinCode(), response.pinCode())) {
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
	public void delete(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
		Account account = getAccount().orElseThrow(() -> new RecordNotFoundException("User"));
		accountRepository.delete(account);
		authService.logoutSessions(request, response, authentication);
	}
}
