package com.whereslist.api.account;

import com.whereslist.api.shared.validation.annotation.ValidPinCode;

import java.time.LocalDate;

public record AccountRequestDTO(boolean agrees, String username, String password, String firstName, String lastName,
		String countryIDNumber, LocalDate dateOfBirth, String gender, Long nationalityId, @ValidPinCode String pinCode,
		String personAlias) {
}