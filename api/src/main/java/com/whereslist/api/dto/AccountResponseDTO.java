package com.whereslist.api.dto;

import java.time.LocalDate;

public record AccountResponseDTO(String username, String name, String surname, LocalDate dateOfBirth,
		String nationality, LocalDate createdAt, LocalDate expiresAt, boolean isEnabled) {
}
