package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.AccountRegisterRequestDTO;
import com.whereslist.api.model.Account;

@Component
public class AccountRegisterRequestMapper {

	public AccountRegisterRequestDTO toDTO(Account account) {

		if (account == null) {
			return null;
		}

		return new AccountRegisterRequestDTO(account.getUsername(), account.getPassword(),
				account.getEmail(), account.getRole());
	}

}
