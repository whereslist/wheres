package com.whereslist.api.account;

import java.time.LocalDate;

public record AccountResponseDTO(String username, String name, String surname, String gender, String countryIDNumber,
		LocalDate dateOfBirth, String nationality, LocalDate createdAt, LocalDate expiresAt, boolean isEnabled) {
}
