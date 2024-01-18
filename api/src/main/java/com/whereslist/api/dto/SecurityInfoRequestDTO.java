package com.whereslist.api.dto;

import java.time.LocalDate;

public record SecurityInfoRequestDTO(LocalDate dateOfBirth, String nationality, String countryIDNumber,
		String filiation, String placeOfBirth, String answerOne) {
}
