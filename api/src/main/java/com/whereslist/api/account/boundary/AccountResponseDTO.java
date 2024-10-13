package com.whereslist.api.account.boundary;

import java.time.LocalDate;

public record AccountResponseDTO(String username, String firstName, String lastName, String countryIDNumber,
		LocalDate dateOfBirth, String gender, String nationality, boolean isEnabled) {
}
