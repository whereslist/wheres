package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.AccountSecurityDetailResponseDTO;
import com.whereslist.api.model.Account;

@Component
public final class AccountSecurityDetailResponseMapper {

	public AccountSecurityDetailResponseDTO toDTO(Account account) {

		if (account == null) {
			return null;
		}

		return new AccountSecurityDetailResponseDTO(account.getUsername(), account.getSecurityDetail().getDateOfBirth(),
				account.getSecurityDetail().getNationality(), account.getSecurityDetail().getPinCode());
	}

}
