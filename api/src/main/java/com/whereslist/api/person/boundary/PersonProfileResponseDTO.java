package com.whereslist.api.person;

import java.time.LocalDate;

public record PersonProfileResponseDTO(Long id, String name, String aliasName, String description, LocalDate createdAt) {
}
