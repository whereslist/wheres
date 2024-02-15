package com.whereslist.api.dto;

import java.time.LocalDate;

public record AccountSecurityDetailResponseDTO(String username, LocalDate dateOfBirth, String nationality,
		String pinCode) {
}
