package com.wheres.api.accountSecurityDetail.application.dto;

import com.wheres.api.shared.validation.annotation.ValidDateOfBirth;
import com.wheres.api.shared.validation.annotation.ValidPinCode;

import java.time.LocalDate;

public record UpdateAccountSecurityDetailsDTO(
        String countryIDNumber,
        @ValidDateOfBirth LocalDate dateOfBirth,
        String gender,
        Long nationalityId,
        @ValidPinCode String pinCode
) {
}