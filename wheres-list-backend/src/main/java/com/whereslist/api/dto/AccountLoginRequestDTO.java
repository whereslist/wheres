package com.whereslist.api.dto;

import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AccountLoginRequestDTO(
		@Length(min = 6, max = 23) @NotBlank(message = "The username cannot be blank") @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d)[a-zA-Z\\d]+$", message = "The username must contain only letters (at least one letter) and numbers (at least one number)") String username,
		@Length(min = 6) @NotBlank(message = "The password cannot be blank") @Pattern(regexp = "^(?=.*[a-zA-Z])(?=.*\\d).{6,}$", message = "The password must contain at least one letter and one number") String password) {
}
