package com.whereslist.api.accountSecurityDetail;

import org.springframework.stereotype.Component;

import com.whereslist.api.account.Account;

@Component
public final class AccountSecurityDetailResponseMapper {

	public AccountSecurityDetailResponseDTO toDTO(Account account) {

		if (account == null) {
			return null;
		}

		return new AccountSecurityDetailResponseDTO(account.getUsername(),
				account.getSecurityDetail().getCountryIDNumber(), account.getSecurityDetail().getDateOfBirth(),
				account.getSecurityDetail().getPinCode());
	}

}
