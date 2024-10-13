package com.whereslist.api.person.boundary;

import java.time.LocalDate;

public record PersonResponseDTO(Long id, String name, String aliasName, String description, LocalDate createdAt,
		LocalDate expiresAt) {
}
