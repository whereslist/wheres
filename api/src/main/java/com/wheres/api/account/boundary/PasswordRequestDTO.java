package com.wheres.api.account.boundary;

import com.wheres.api.shared.validation.annotation.ValidPassword;

public record PasswordRequestDTO(@ValidPassword String password) {

}
