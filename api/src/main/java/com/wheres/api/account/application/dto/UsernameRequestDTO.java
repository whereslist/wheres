package com.wheres.api.account.application.dto;

import com.wheres.api.shared.validation.annotation.ValidUsername;

public record UsernameRequestDTO(@ValidUsername String username) {

}
