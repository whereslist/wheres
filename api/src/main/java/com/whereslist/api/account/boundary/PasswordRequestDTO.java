package com.whereslist.api.account.boundary;

import com.whereslist.api.shared.validation.annotation.ValidPassword;

public record PasswordRequestDTO(@ValidPassword String password) {

}
