package com.whereslist.api.alias;

import com.whereslist.api.shared.validation.annotation.ValidAlias;

public record AliasNameRequestDTO(@ValidAlias String aliasName) {
}
