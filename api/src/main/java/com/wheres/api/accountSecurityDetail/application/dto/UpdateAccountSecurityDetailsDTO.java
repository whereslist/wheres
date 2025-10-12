package com.wheres.api.accountSecurityDetail.application.dto;

import com.wheres.api.shared.validation.annotation.ValidDateOfBirth;
import com.wheres.api.shared.validation.annotation.ValidPinCode;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateAccountSecurityDetailsDTO(
        @ValidDateOfBirth
        LocalDate dateOfBirth,
        String gender,
        UUID nationalityId,
        @ValidPinCode
        String pinCode
) {
}