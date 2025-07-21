package com.wheres.api.account.application.dto;

import com.wheres.api.shared.validation.annotation.ValidPassword;

public record PasswordRequestDTO(@ValidPassword String password) {

}
