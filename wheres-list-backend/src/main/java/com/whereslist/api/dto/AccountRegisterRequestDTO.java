package com.whereslist.api.dto;

import com.whereslist.api.model.Role;

public record AccountRegisterRequestDTO(String username, String password, String email, Role role) {
}