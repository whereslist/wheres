package com.wheres.api.search.domain.entity;

public record SearchPlaceResult(
        String aliasName,
        String photoUrl,
        String name,
        String address,
        String category
) {}