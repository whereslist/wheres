package com.wheres.api.search.application.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Minimal DTO for search suggestion dropdown.
 * Contains only the fields needed to render a suggestion item.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SuggestionResultDTO(
        String type,
        String name,
        String aliasName,   // nullable — alias-based entities (place, event, person, service_provider)
        String slug,        // nullable — slug-based entities (product, service, announcement)
        String photoUrl,
        String contextHint  // pre-formatted signal: "aberto agora", "15 mar", "R$ 50/h", "★ 4.5", etc.
) {}
