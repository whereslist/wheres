package com.whereslist.api.person.boundary;

import java.time.LocalDate;

public record PersonResponseDTO(String name,
                                String photoUrl,
                                String aliasName,
                                String description,
                                LocalDate createdAt,
                                LocalDate expiresAt) {
}
