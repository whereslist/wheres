package com.wheres.api.account.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record NewUsernameDTO(
        @Email
        @NotBlank
        String username
) {
}
