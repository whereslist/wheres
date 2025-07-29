package com.wheres.api.account.application.dto;

import com.wheres.api.shared.validation.annotation.ValidPassword;
import jakarta.validation.constraints.NotBlank;

public record NewPasswordDTO(
        @ValidPassword
        @NotBlank
        String password
) {

}
