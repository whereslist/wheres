package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.AccountResponseDTO;
import com.whereslist.api.model.Account;

@Component
public class AccountResponseMapper {

	public AccountResponseDTO toDTO(Account account) {

		if (account == null) {
			return null;
		}

		return new AccountResponseDTO(account.getUsername(), account.getHolderInformation().getName(),
				account.getHolderInformation().getSurname(), account.getHolderInformation().getEmail(),
				account.getHolderInformation().getNationality(),
				account.getHolderInformation().getSecurityInformation().getDateOfBirth(),
				account.getHolderInformation().getSecurityInformation().getFiliation(),
				account.getHolderInformation().getSecurityInformation().getPlaceOfBirth(), account.getCreatedAt(),
				account.getExpiresAt(), account.isEnabled());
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
			account.getHolderInformation().setName(accountResponseDTO.name());
		}
		if (accountResponseDTO.surname() != null) {
			account.getHolderInformation().setSurname(accountResponseDTO.surname());
		}
		if (accountResponseDTO.email() != null) {
			account.getHolderInformation().setEmail(accountResponseDTO.email());
		}
		if (accountResponseDTO.nationality() != null) {
			account.getHolderInformation().setNationality(accountResponseDTO.nationality());
		}
		if (accountResponseDTO.dateOfBirth() != null) {
			account.getHolderInformation().getSecurityInformation().setDateOfBirth(accountResponseDTO.dateOfBirth());
		}
		if (accountResponseDTO.filiation() != null) {
			account.getHolderInformation().getSecurityInformation().setFiliation(accountResponseDTO.filiation());
		}
		if (accountResponseDTO.placeOfBirth() != null) {
			account.getHolderInformation().getSecurityInformation().setPlaceOfBirth(accountResponseDTO.placeOfBirth());
		}
		if (accountResponseDTO.createdAt() != null) {
			account.setExpiresAt(accountResponseDTO.createdAt());
		}
		if (accountResponseDTO.isEnabled()) {
			account.setEnabled(accountResponseDTO.isEnabled());
		}
		return account;
	}

}
