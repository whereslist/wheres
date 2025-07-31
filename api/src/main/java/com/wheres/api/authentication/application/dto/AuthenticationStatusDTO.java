package com.wheres.api.authentication.application.dto;

import com.wheres.api.account.application.dto.AccountResponseDTO;

public record AuthenticationStatusDTO(
        boolean isAuthenticated,
        AccountResponseDTO user
) {
}
