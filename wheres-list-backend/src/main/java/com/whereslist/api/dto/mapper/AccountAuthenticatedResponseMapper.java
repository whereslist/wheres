package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.AccountAuthenticatedResponseDTO;
import com.whereslist.api.model.Account;

@Component
public class AccountAuthenticatedResponseMapper {

	public AccountAuthenticatedResponseDTO toDTO(Account account) {

		if (account == null) {
			return null;
		}

		return new AccountAuthenticatedResponseDTO(account.getUsername(), account.getName(), account.getSurname(),
				account.getEmail(), account.getDateOfBirth(), account.getCountryOfOrigin(), account.getCreationDate(),
				account.getExpirationDate(), account.isEnabled());
	}

	public Account toAccount(AccountAuthenticatedResponseDTO accountAuthenticatedResponseDTO) {
		if (accountAuthenticatedResponseDTO == null) {
			return null;
		}

		Account account = new Account();
		if (accountAuthenticatedResponseDTO.username() != null) {
			account.setUsername(accountAuthenticatedResponseDTO.username());
		}
		if (accountAuthenticatedResponseDTO.name() != null) {
			account.setName(accountAuthenticatedResponseDTO.name());
		}
		if (accountAuthenticatedResponseDTO.surname() != null) {
			account.setSurname(accountAuthenticatedResponseDTO.surname());
		}
		if (accountAuthenticatedResponseDTO.email() != null) {
			account.setEmail(accountAuthenticatedResponseDTO.email());
		}
		if (accountAuthenticatedResponseDTO.dateOfBirth() != null) {
			account.setDateOfBirth(accountAuthenticatedResponseDTO.dateOfBirth());
		}
		if (accountAuthenticatedResponseDTO.countryOfOrigin() != null) {
			account.setCountryOfOrigin(accountAuthenticatedResponseDTO.countryOfOrigin());
		}
		if (accountAuthenticatedResponseDTO.creationDate() != null) {
			account.setCreationDate(accountAuthenticatedResponseDTO.creationDate());
		}
		if (accountAuthenticatedResponseDTO.expirationDate() != null) {
			account.setExpirationDate(accountAuthenticatedResponseDTO.expirationDate());
		}
		if (accountAuthenticatedResponseDTO.isEnabled()) {
			account.setEnabled(accountAuthenticatedResponseDTO.isEnabled());
		}
		return account;
	}

}
