package com.wheres.api.accountSecurityDetail.application.dto;

import com.wheres.api.shared.validation.annotation.ValidPinCode;

import java.io.Serializable;
import java.time.LocalDate;

public record AccountSecurityDetailRequestDTO(
        String countryIDNumber,
        LocalDate dateOfBirth,
        @ValidPinCode String pinCode
) implements Serializable {
}
