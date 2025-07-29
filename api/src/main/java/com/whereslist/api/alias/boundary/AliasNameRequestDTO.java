package com.whereslist.api.alias.boundary;

import com.whereslist.api.shared.validation.annotation.ValidAlias;

public record AliasNameRequestDTO(@ValidAlias String aliasName) {
}
