package com.whereslist.api.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Pattern;

public record AccountCreateRequestDTO(String username, String password, String name, String surname, String email,
		LocalDate dateOfBirth, String nationality, String countryIDNumber, String filiation, String placeOfBirth,
		Long securityQuestionOneId,
		@Pattern(regexp = "^[a-zA-Z0-9]+$", message = "Answer must contain only letters or numbers") String answerOne) {
}