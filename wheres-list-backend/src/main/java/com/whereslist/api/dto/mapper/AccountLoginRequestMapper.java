package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.AccountLoginRequestDTO;
import com.whereslist.api.model.Account;

@Component
public class AccountLoginRequestMapper {

	public AccountLoginRequestDTO toDTO(Account account) {

		if (account == null) {
			return null;
		}

		return new AccountLoginRequestDTO(account.getUsername(), account.getPassword());
	}

}
