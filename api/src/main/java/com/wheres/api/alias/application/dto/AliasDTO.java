package com.wheres.api.alias.application.dto;

import com.wheres.api.alias.domain.model.AliasType;

public record AliasDTO(
        String aliasName,
        AliasType aliasType
) {
}