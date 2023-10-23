package com.whereslist.api.dto;

import java.time.LocalDate;

public record AccountAuthenticatedResponseDTO(String username, String name, String surname, String email,
		LocalDate dateOfBirth, String countryOfOrigin, LocalDate creationDate, LocalDate expirationDate,
		boolean isEnabled) {
}
