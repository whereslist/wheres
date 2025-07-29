package com.wheres.api.accountSecurityDetail.application.dto;

import com.wheres.api.shared.validation.annotation.ValidDateOfBirth;
import com.wheres.api.shared.validation.annotation.ValidPinCode;
import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;
import java.time.LocalDate;

public record AccountSecurityDetailRequestDTO(
        @ValidDateOfBirth
        LocalDate dateOfBirth,
        @NotBlank
        @ValidPinCode
        String pinCode
) implements Serializable {
}
