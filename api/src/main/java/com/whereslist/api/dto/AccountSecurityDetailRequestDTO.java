package com.whereslist.api.dto;

import java.time.LocalDate;

public record AccountSecurityDetailRequestDTO(LocalDate dateOfBirth, String nationality, String pinCode) {
}
