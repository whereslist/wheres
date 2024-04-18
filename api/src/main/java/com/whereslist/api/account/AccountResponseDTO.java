package com.whereslist.api.account;

import java.time.LocalDate;

public record AccountResponseDTO(String username, String firstName, String lastName, String countryIDNumber,
		LocalDate dateOfBirth, String gender, String nationality, LocalDate createdAt, LocalDate expiresAt, boolean isEnabled) {
}
