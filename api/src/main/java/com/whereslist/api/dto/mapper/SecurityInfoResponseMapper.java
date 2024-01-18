package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.SecurityInfoResponseDTO;
import com.whereslist.api.model.Account;

@Component
public final class SecurityInfoResponseMapper {

	public SecurityInfoResponseDTO toDTO(Account account) {

		if (account == null) {
			return null;
		}

		return new SecurityInfoResponseDTO(account.getUsername(), account.getSecurityInfo().getDateOfBirth(),
				account.getSecurityInfo().getNationality(), account.getSecurityInfo().getCountryIDNumber(),
				account.getSecurityInfo().getFiliation(), account.getSecurityInfo().getPlaceOfBirth(),
				account.getSecurityInfo().getAnswerOne());
	}

}
