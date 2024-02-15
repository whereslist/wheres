package com.whereslist.api.dto;

import java.time.LocalDate;

public record AccountCreateRequestDTO(boolean agrees, String username, String password, String name, String surname,
		String gender, String countryIDNumber, LocalDate dateOfBirth, String nationality, String pinCode) {
}