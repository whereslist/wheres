package com.whereslist.api.dto;

import java.time.LocalDate;

public record SecurityInfoResponseDTO(String username, LocalDate dateOfBirth, String nationality,
		String countryIDNumber, String filiation, String placeOfBirth, String answerOne) {
}
