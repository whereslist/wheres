package com.whereslist.api.account;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.auth.AuthService;
import com.whereslist.api.nationality.Nationality;
import com.whereslist.api.nationality.NationalityRepository;
import com.whereslist.api.shared.enumerator.Gender;
import com.whereslist.api.shared.exception.ElementAlreadyPresentException;
import com.whereslist.api.shared.exception.ElementNotFoundException;
import com.whereslist.api.shared.exception.RecordNotFoundException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;

@Validated
@Service
public class AccountService {
	private final AccountRepository accountRepository;
	private final NationalityRepository nationalityRepository;
	private final AccountRequestMapper accountCreateRequestMapper;
	private final PasswordEncoder passwordEncoder;
	private final AuthService authService;

	public AccountService(AccountRepository accountRepository, NationalityRepository nationalityRepository,
			AccountRequestMapper accountCreateRequestMapper, PasswordEncoder passwordEncoder, AuthService authService) {
		this.accountRepository = accountRepository;
		this.nationalityRepository = nationalityRepository;
		this.accountCreateRequestMapper = accountCreateRequestMapper;
		this.passwordEncoder = passwordEncoder;
		this.authService = authService;
	}

	public Optional<Account> findAccountByUsername(String username) {
		return accountRepository.findByUsername(username);
	}

	public Optional<Account> getAccount() {
		String username = authService.getUsername();
		return accountRepository.findByUsername(username);
	}

	public Long getId() {
		return getAccount().orElseThrow(() -> new RecordNotFoundException("User")).getId();
	}

	@Transactional
	public void create(AccountRequestDTO accountRequestDTO) {

		Nationality nationality = nationalityRepository.findById(accountRequestDTO.nationalityId())
				.orElseThrow(() -> new IllegalArgumentException("Nationality not found"));

		Account account = accountCreateRequestMapper.toAccount(accountRequestDTO, nationality, passwordEncoder);
		accountRepository.save(account);
	}

	@Transactional
	public void updateUsername(HttpServletRequest request, HttpServletResponse response, Authentication authentication,
			UsernameRequestDTO usernameRequestDTO) {

		Account account = getAccount().orElseThrow(() -> new RecordNotFoundException("User"));

		if (findAccountByUsername(usernameRequestDTO.username()).isPresent()) {
			throw new ElementAlreadyPresentException(usernameRequestDTO.username());
		}

		account.setUsername(usernameRequestDTO.username());

		accountRepository.save(account);
		authService.logoutSessions(request, response, authentication);
	}

	@Transactional
	public void changePassword(String username, PasswordRequestDTO password) {
		Account account = findAccountByUsername(username).orElseThrow(() -> new RecordNotFoundException(username));
		account.setPassword(passwordEncoder.encode(password.password()));
		accountRepository.save(account);
	}

	@Transactional
	public void updatePassword(HttpServletRequest request, HttpServletResponse response, Authentication authentication,
			String password) {

		Account account = getAccount().orElseThrow(() -> new RecordNotFoundException("User"));

		account.setPassword(passwordEncoder.encode(password));
		accountRepository.save(account);
		authService.logoutSessions(request, response, authentication);
	}

	@Transactional
	public void updateBasicInfo(Map<String, Object> updates) {

		Account account = getAccount().orElseThrow(() -> new RecordNotFoundException("User"));

		updates.forEach((key, value) -> {
			switch (key) {
			case "name":
				account.setFirstName((String) value);
				break;
			case "surname":
				account.setLastName((String) value);
				break;
			case "gender":
				account.setGender(Gender.convertValue((String) value));
				break;
			default:
				throw new ElementNotFoundException(key);
			}
		});

		accountRepository.save(account);
	}

	@Transactional
	public Account updateCountryIDNumber(String countryIDNumber) {

		Account account = getAccount().orElseThrow(() -> new RecordNotFoundException("User"));

		account.getSecurityDetail().setCountryIDNumber(countryIDNumber);

		return accountRepository.save(account);
	}

	@Transactional
	public Account updateDateOfBirth(LocalDate dateOfBirth) {

		Account account = getAccount().orElseThrow(() -> new RecordNotFoundException("User"));

		account.getSecurityDetail().setDateOfBirth(dateOfBirth);

		return accountRepository.save(account);
	}

	@Transactional
	public Account updatePinCode(String pinCode) {

		Account account = getAccount().orElseThrow(() -> new RecordNotFoundException("User"));

		account.getSecurityDetail().setPinCode(passwordEncoder.encode(pinCode));

		return accountRepository.save(account);
	}

	@Transactional
	public void delete(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
		Account account = getAccount().orElseThrow(() -> new RecordNotFoundException("User"));
		accountRepository.delete(account);
		authService.logoutSessions(request, response, authentication);
	}
}
