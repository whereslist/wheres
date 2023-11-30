package com.whereslist.api.dto.mapper;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.whereslist.api.dto.AccountCreateRequestDTO;
import com.whereslist.api.model.Account;

@Component
public final class AccountCreateRequestMapper {

	public AccountCreateRequestDTO toDTO(Account account) {

		if (account == null) {
			return null;
		}

		return new AccountCreateRequestDTO(account.getUsername(), account.getPassword(),
				account.getHolderInformation().getName(), account.getHolderInformation().getSurname(),
				account.getHolderInformation().getEmail(), account.getHolderInformation().getNationality(),
				account.getHolderInformation().getSecurityInformation().getDateOfBirth(),
				account.getHolderInformation().getSecurityInformation().getFiliation(),
				account.getHolderInformation().getSecurityInformation().getPlaceOfBirth(),
				account.getHolderInformation().getSecurityInformation().getSecurityQuestionOne(),
				account.getHolderInformation().getSecurityInformation().getSecurityQuestionTwo(), account.getRole());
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
			account.getHolderInformation().setName(accountCreateRequestDTO.name());
		}
		if (accountCreateRequestDTO.surname() != null) {
			account.getHolderInformation().setSurname(accountCreateRequestDTO.surname());
		}
		if (accountCreateRequestDTO.email() != null) {
			account.getHolderInformation().setEmail(accountCreateRequestDTO.email());
		}
		if (accountCreateRequestDTO.nationality() != null) {
			account.getHolderInformation().setNationality(accountCreateRequestDTO.nationality());
		}
		if (accountCreateRequestDTO.dateOfBirth() != null) {
			account.getHolderInformation().getSecurityInformation()
					.setDateOfBirth(accountCreateRequestDTO.dateOfBirth());
		}
		if (accountCreateRequestDTO.filiation() != null) {
			account.getHolderInformation().getSecurityInformation().setFiliation(accountCreateRequestDTO.filiation());
		}
		if (accountCreateRequestDTO.placeOfBirth() != null) {
			account.getHolderInformation().getSecurityInformation()
					.setPlaceOfBirth(accountCreateRequestDTO.placeOfBirth());
		}
		if (accountCreateRequestDTO.securityQuestionOne() != null) {
			account.getHolderInformation().getSecurityInformation()
					.setSecurityQuestionOne(accountCreateRequestDTO.securityQuestionOne());
		}
		if (accountCreateRequestDTO.securityQuestionTwo() != null) {
			account.getHolderInformation().getSecurityInformation()
					.setSecurityQuestionTwo(accountCreateRequestDTO.securityQuestionTwo());
		}
		account.setAccountNonExpired(true);
		account.setAccountNonLocked(true);
		account.setEnabled(false);
		if (accountCreateRequestDTO.role() != null) {
			account.setRole(accountCreateRequestDTO.role());
		}

		return account;
	}

}
