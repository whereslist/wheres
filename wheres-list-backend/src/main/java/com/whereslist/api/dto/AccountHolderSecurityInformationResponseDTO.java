package com.whereslist.api.dto;

import java.time.LocalDate;

public record AccountHolderSecurityInformationResponseDTO(String username, LocalDate dateOfBirth, String filiation,
		String placeOfBirth, String answerOne, String answerTwo) {

	public boolean isTwoQuestionsEnabled() {
		return answerOne != null && answerTwo != null;
	}
}
