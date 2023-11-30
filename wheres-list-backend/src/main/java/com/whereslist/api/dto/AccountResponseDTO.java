package com.whereslist.api.dto;

import java.time.LocalDate;

public record AccountResponseDTO(String username, String name, String surname, String email, String nationality,
		LocalDate dateOfBirth, String filiation, String placeOfBirth, LocalDate createdAt, LocalDate expiresAt,
		boolean isEnabled) {
}
