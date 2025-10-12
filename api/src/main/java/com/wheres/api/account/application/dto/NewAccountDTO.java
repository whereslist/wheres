package com.wheres.api.account.application.dto;

import com.wheres.api.shared.validation.annotation.ValidDateOfBirth;
import com.wheres.api.shared.validation.annotation.ValidPassword;
import com.wheres.api.shared.validation.annotation.ValidPinCode;
import com.wheres.api.shared.validation.annotation.ValidUsername;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record NewAccountDTO(
        boolean agrees,
        @ValidUsername @NotBlank String username,
        @ValidPassword @NotBlank String password,
        @NotBlank String firstName,
        @ValidDateOfBirth LocalDate dateOfBirth,
        String gender,
        @NotNull UUID nationalityId,
        @ValidPinCode @NotBlank String pinCode
) {
}