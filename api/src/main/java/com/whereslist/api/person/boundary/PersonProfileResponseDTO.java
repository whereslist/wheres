package com.whereslist.api.person.boundary;

import java.time.LocalDate;

public record PersonProfileResponseDTO(String name,
                                       String photoUrl,
                                       String aliasName,
                                       String description,
                                       LocalDate createdAt) {
}
