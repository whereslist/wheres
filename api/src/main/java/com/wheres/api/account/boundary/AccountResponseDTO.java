package com.wheres.api.account.boundary;

import com.wheres.api.nationality.application.dto.NationalityResponseDTO;

import java.time.LocalDate;

public record AccountResponseDTO(String username,
								 String firstName,
								 String lastName,
								 String countryIDNumber,
								 LocalDate dateOfBirth,
								 String gender,
								 NationalityResponseDTO nationality,
								 boolean isEnabled) {
}
