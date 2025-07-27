package com.wheres.api.accountSecurityDetail.application.dto;

import java.io.Serializable;
import java.time.LocalDate;

public record AccountSecurityDetailResponseDTO(
        String username,
        String countryIDNumber,
        LocalDate dateOfBirth,
        String pinCode
) implements Serializable {
}
