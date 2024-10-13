package com.whereslist.api.account.boundary;

import com.whereslist.api.shared.validation.annotation.ValidUsername;

public record UsernameRequestDTO(@ValidUsername String username) {

}
