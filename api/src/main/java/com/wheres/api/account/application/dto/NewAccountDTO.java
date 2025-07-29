package com.wheres.api.account.application.dto;

import com.wheres.api.shared.validation.annotation.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record NewAccountDTO(
        boolean agrees,
        @ValidUsername @NotBlank String username,
        @ValidPassword @NotBlank String password,
        @NotBlank String firstName,
        String lastName,
        @ValidDateOfBirth LocalDate dateOfBirth,
        String gender,
        @NotNull Long nationalityId,
        @ValidPinCode @NotBlank String pinCode,
        @ValidAlias @NotBlank String personAliasName
) {
}