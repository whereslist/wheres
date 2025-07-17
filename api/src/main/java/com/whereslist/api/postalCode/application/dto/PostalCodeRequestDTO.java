package com.whereslist.api.postalCode.application.dto;

public record PostalCodeRequestDTO(
        String code,
        Long countryId) {
}
