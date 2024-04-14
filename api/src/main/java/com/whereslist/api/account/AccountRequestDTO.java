package com.whereslist.api.account;

import java.time.LocalDate;

public record AccountRequestDTO(boolean agrees, String username, String password, String firstName, String lastName,
		String gender, String countryIDNumber, LocalDate dateOfBirth, Long nationalityId, String pinCode) {
}