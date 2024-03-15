package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.AccountResponseDTO;
import com.whereslist.api.model.Account;
import com.whereslist.api.model.enumerator.Gender;

@Component
public class AccountResponseMapper {

	public AccountResponseDTO toDTO(Account account) {

		if (account == null) {
			return null;
		}

		return new AccountResponseDTO(account.getUsername(), account.getName(), account.getSurname(),
				account.getGender().getValue(), account.getSecurityDetail().getCountryIDNumber(),
				account.getSecurityDetail().getDateOfBirth(), account.getSecurityDetail().getNationality(),
				account.getCreatedAt(), account.getExpiresAt(), account.isEnabled());
	}

	public Account toAccount(AccountResponseDTO accountResponseDTO) {
		if (accountResponseDTO == null) {
			return null;
		}

		Account account = new Account(accountResponseDTO.createdAt(), accountResponseDTO.expiresAt()); /* corrigir */
		if (accountResponseDTO.username() != null) {
			account.setUsername(accountResponseDTO.username());
		}
		if (accountResponseDTO.name() != null) {
			account.setName(accountResponseDTO.name());
		}
		if (accountResponseDTO.surname() != null) {
			account.setSurname(accountResponseDTO.surname());
		}
		if (accountResponseDTO.gender() != null) {
			account.setGender(Gender.convertValue(accountResponseDTO.gender()));
		}
		if (accountResponseDTO.countryIDNumber() != null) {
			account.getSecurityDetail().setCountryIDNumber(accountResponseDTO.countryIDNumber());
		}
		if (accountResponseDTO.dateOfBirth() != null) {
			account.getSecurityDetail().setDateOfBirth(accountResponseDTO.dateOfBirth());
		}
		if (accountResponseDTO.nationality() != null) {
			account.getSecurityDetail().setNationality(accountResponseDTO.nationality());
		}
		if (accountResponseDTO.createdAt() != null) {
			account.setCreatedAt(accountResponseDTO.createdAt());
		}
		if (accountResponseDTO.expiresAt() != null) {
			account.setExpiresAt(accountResponseDTO.createdAt());
		}
		if (accountResponseDTO.isEnabled()) {
			account.setEnabled(accountResponseDTO.isEnabled());
		}
		return account;
	}

}
