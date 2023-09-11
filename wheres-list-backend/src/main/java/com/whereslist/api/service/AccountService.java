package com.whereslist.api.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.whereslist.api.dto.AccountRegisterRequestDTO;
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

	public AccountService(AccountRepository accountRepository, PasswordEncoder passwordEncoder) {
		this.accountRepository = accountRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public void register(AccountRegisterRequestDTO accountRegisterRequestDTO) {
		 Account account = new Account();
		 account.setUsername(accountRegisterRequestDTO.username());
		 account.setPassword(passwordEncoder.encode(accountRegisterRequestDTO.password()));
		 account.setEmail(accountRegisterRequestDTO.email());
		 account.setRole(accountRegisterRequestDTO.role());
		 accountRepository.save(account);
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Account account = accountRepository.findByUsername(username)
				.orElseThrow(() -> new RecordNotFoundException("Not found" + username));
		return new User(account.getUsername(), account.getPassword(), account.getAuthorities());
	}

}
