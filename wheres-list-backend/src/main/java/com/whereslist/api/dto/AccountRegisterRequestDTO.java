package com.whereslist.api.dto;

import java.time.LocalDate;

import com.whereslist.api.model.Role;

public record AccountRegisterRequestDTO(String username, String password, String name, String surname, String email,
		LocalDate dateOfBirth, String countryOfOrigin, Role role) {
}