package com.wheres.api.account.application.dto;

import java.time.LocalDate;

public record AccountRequestDTO(
        boolean agrees,
        String username,
        String password,
        String firstName,
        String lastName,
        String countryIDNumber,
        LocalDate dateOfBirth,
        String gender,
        Long nationalityId,
        String pinCode,
        String personAlias
) {
}