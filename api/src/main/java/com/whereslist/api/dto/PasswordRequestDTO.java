package com.whereslist.api.dto;

import com.whereslist.api.validation.annotation.ValidPassword;

public record PasswordRequestDTO(@ValidPassword String password) {

}
