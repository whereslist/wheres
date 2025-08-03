package com.wheres.api.authentication.application.dto;

import com.wheres.api.account.application.dto.UserDTO;

public record AuthenticationStatusDTO(
        boolean isAuthenticated,
        UserDTO user
) {
}
