package com.wheres.api.language.application.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateLanguageRequestDTO(
        @NotBlank
        String languageCode
) {
}
