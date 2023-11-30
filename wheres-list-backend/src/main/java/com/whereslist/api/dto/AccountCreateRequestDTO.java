package com.whereslist.api.dto;

import java.time.LocalDate;

import com.whereslist.api.model.AccountSecurityQuestion;
import com.whereslist.api.model.Role;

public record AccountCreateRequestDTO(String username, String password, String name, String surname, String email,
		String nationality, LocalDate dateOfBirth, String filiation, String placeOfBirth,
		AccountSecurityQuestion securityQuestionOne, AccountSecurityQuestion securityQuestionTwo, Role role) {
}