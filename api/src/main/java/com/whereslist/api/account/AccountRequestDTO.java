package com.whereslist.api.account;

import java.time.LocalDate;

public record AccountRequestDTO(boolean agrees, String username, String password, String name, String surname,
		String gender, String countryIDNumber, LocalDate dateOfBirth, String nationality, String pinCode) {
}