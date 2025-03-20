package com.whereslist.api.place.boundary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CategoryRequestDTO(Long categoryId) {
}
