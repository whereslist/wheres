package com.whereslist.api.dto.mapper;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.whereslist.api.dto.AccountCreateRequestDTO;
import com.whereslist.api.model.Account;
import com.whereslist.api.model.Role;

@Component
public final class AccountCreateRequestMapper {

	public AccountCreateRequestDTO toDTO(Account account) {

		if (account == null) {
			return null;
		}

		return new AccountCreateRequestDTO(account.getUsername(), account.getPassword(), account.getName(),
				account.getSurname(), account.getEmail(), account.getSecurityInfo().getDateOfBirth(),
				account.getSecurityInfo().getNationality(), account.getSecurityInfo().getCountryIDNumber(),
				account.getSecurityInfo().getFiliation(), account.getSecurityInfo().getPlaceOfBirth(),
				account.getSecurityInfo().getSecurityQuestionOneId(), account.getSecurityInfo().getAnswerOne());
	}

	public Account toAccount(AccountCreateRequestDTO accountCreateRequestDTO, PasswordEncoder passwordEncoder) {
		if (accountCreateRequestDTO == null) {
			return null;
		}
	
		Account account = new Account();

		if (accountCreateRequestDTO.username() != null) {
			account.setUsername(accountCreateRequestDTO.username());
		}
		if (accountCreateRequestDTO.password() != null) {
			account.setPassword(passwordEncoder.encode(accountCreateRequestDTO.password()));
		}
		if (accountCreateRequestDTO.name() != null) {
			account.setName(accountCreateRequestDTO.name());
		}
		if (accountCreateRequestDTO.surname() != null) {
			account.setSurname(accountCreateRequestDTO.surname());
		}
		if (accountCreateRequestDTO.email() != null) {
			account.setEmail(accountCreateRequestDTO.email());
		}
		if (accountCreateRequestDTO.dateOfBirth() != null) {
			account.getSecurityInfo().setDateOfBirth(accountCreateRequestDTO.dateOfBirth());
		}
		if (accountCreateRequestDTO.nationality() != null) {
			account.getSecurityInfo().setNationality(accountCreateRequestDTO.nationality());
		}
		if (accountCreateRequestDTO.countryIDNumber() != null) {
			account.getSecurityInfo().setCountryIDNumber(passwordEncoder.encode(accountCreateRequestDTO.countryIDNumber()));
		}
		if (accountCreateRequestDTO.filiation() != null) {
			account.getSecurityInfo().setFiliation(passwordEncoder.encode(accountCreateRequestDTO.filiation()));
		}
		if (accountCreateRequestDTO.placeOfBirth() != null) {
			account.getSecurityInfo().setPlaceOfBirth(passwordEncoder.encode(accountCreateRequestDTO.placeOfBirth()));
		}
		if (accountCreateRequestDTO.securityQuestionOneId() != null) {
			account.getSecurityInfo().setSecurityQuestionOneId(accountCreateRequestDTO.securityQuestionOneId());
		}
		if (accountCreateRequestDTO.answerOne() != null) {
			account.getSecurityInfo().setAnswerOne(passwordEncoder.encode(accountCreateRequestDTO.answerOne()));
		}
		account.setAccountNonExpired(true);
		account.setAccountNonLocked(true);
		account.setEnabled(false);
		account.setRole(Role.ROLE_USER);

		return account;
	}

}
