package com.wheres.api.search.domain.entity;

public record SearchResult(
        String type,
        String aliasName,
        String photoUrl,
        String name,
        String description
) {
}
