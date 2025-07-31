package com.wheres.api.authentication.application.dto;

public record LoginRequestDTO(
        String username,
        String password
) {
}
