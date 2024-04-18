package com.whereslist.api.account;

import org.springframework.stereotype.Component;

@Component
public class AccountResponseMapper {

	public AccountResponseDTO toDTO(Account account) {

		if (account == null) {
			return null;
		}

		return new AccountResponseDTO(account.getUsername(), account.getFirstName(), account.getLastName(),
				account.getSecurityDetail().getCountryIDNumber(), account.getSecurityDetail().getDateOfBirth(),
				account.getSecurityDetail().getGender().getValue(),
				account.getSecurityDetail().getNationality().getName(), account.getCreatedAt(), account.getExpiresAt(),
				account.isEnabled());
	}

}
