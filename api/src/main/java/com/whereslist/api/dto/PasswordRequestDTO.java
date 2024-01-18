package com.whereslist.api.dto;

import com.whereslist.api.validation.ValidPassword;

public record PasswordRequestDTO(@ValidPassword String password) {

}
