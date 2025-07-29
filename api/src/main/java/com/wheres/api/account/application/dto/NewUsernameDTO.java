package com.wheres.api.account.application.dto;

import com.wheres.api.shared.validation.annotation.ValidUsername;
import jakarta.validation.constraints.NotBlank;

public record NewUsernameDTO(
        @ValidUsername
        @NotBlank
        String username
) {
}
