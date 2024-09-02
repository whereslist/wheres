package com.whereslist.api.account;

import com.whereslist.api.shared.validation.annotation.ValidUsername;

public record UsernameRequestDTO(@ValidUsername String username) {

}
