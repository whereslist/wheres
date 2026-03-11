package com.wheres.api.search.domain.entity;

public record SearchEventResult(
        String type,
        String aliasName,
        String photoUrl,
        String name,
        String description,
        String address
) {}
