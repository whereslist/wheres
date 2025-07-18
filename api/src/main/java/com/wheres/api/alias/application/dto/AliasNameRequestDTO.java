package com.wheres.api.alias.application.dto;

import com.wheres.api.shared.validation.annotation.ValidAlias;

public record AliasNameRequestDTO(@ValidAlias String aliasName) {
}
