package com.wheres.api.search.domain.entity;

public record SearchPersonResult(
        String aliasName,
        String photoUrl,
        String name
) {
}