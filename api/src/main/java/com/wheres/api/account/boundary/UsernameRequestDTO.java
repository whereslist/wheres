package com.wheres.api.account.boundary;

import com.wheres.api.shared.validation.annotation.ValidUsername;

public record UsernameRequestDTO(@ValidUsername String username) {

}
