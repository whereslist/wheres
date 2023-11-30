package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.AccountHolderSecurityInformationResponseDTO;
import com.whereslist.api.model.Account;

@Component
public final class AccountHolderSecurityInformationResponseMapper {

	public AccountHolderSecurityInformationResponseDTO toDTO(Account account) {

		if (account == null) {
			return null;
		}

		return new AccountHolderSecurityInformationResponseDTO(account.getUsername(),
				account.getHolderInformation().getSecurityInformation().getDateOfBirth(),
				account.getHolderInformation().getSecurityInformation().getFiliation(),
				account.getHolderInformation().getSecurityInformation().getPlaceOfBirth(),
				account.getHolderInformation().getSecurityInformation().getSecurityQuestionOne().getAnswer(),
				account.getHolderInformation().getSecurityInformation().getSecurityQuestionTwo().getAnswer());
	}

}
