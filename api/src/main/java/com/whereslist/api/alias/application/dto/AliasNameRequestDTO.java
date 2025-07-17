package com.whereslist.api.alias.application.dto;

import com.whereslist.api.shared.validation.annotation.ValidAlias;

public record AliasNameRequestDTO(@ValidAlias String aliasName) {
}
