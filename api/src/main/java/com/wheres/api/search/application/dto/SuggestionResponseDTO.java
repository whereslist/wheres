package com.wheres.api.search.application.dto;

import java.util.List;

/**
 * Response DTO for the search suggestion endpoint.
 */
public record SuggestionResponseDTO(List<SuggestionResultDTO> results) {}
