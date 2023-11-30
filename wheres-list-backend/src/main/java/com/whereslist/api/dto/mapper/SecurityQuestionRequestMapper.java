package com.whereslist.api.dto.mapper;

import org.springframework.stereotype.Component;

import com.whereslist.api.dto.SecurityQuestionRequestDTO;
import com.whereslist.api.model.Account;

@Component
public final class SecurityQuestionRequestMapper {

	public SecurityQuestionRequestDTO toDTO(Account account, String option) {

		if (account == null) {
			return null;
		}
		if (option == null) {
			return null;
		}
		if (option.equals("one")) {
			return new SecurityQuestionRequestDTO(
					account.getHolderInformation().getSecurityInformation().getSecurityQuestionOne().getId(),
					account.getHolderInformation().getSecurityInformation().getSecurityQuestionOne().getAnswer());
		} else if (option.equals("two")) {
			return new SecurityQuestionRequestDTO(
					account.getHolderInformation().getSecurityInformation().getSecurityQuestionTwo().getId(),
					account.getHolderInformation().getSecurityInformation().getSecurityQuestionTwo().getAnswer());
		}
		return null;
	}

}
