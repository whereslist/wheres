package com.wheres.api.account.application.dto;


import com.wheres.api.nationality.application.dto.NationalityDTO;

import java.time.LocalDate;

public record AccountResponseDTO(
        String username,
        String firstName,
        String lastName,
        String countryIDNumber,
        LocalDate dateOfBirth,
        String gender,
        NationalityDTO nationality,
        boolean isEnabled
) {
}
