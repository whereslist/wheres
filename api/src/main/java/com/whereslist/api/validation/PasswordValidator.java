package com.whereslist.api.validation;

import com.whereslist.api.validation.annotation.ValidPassword;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {

    @Override
    public void initialize(ValidPassword constraintAnnotation) {
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null || password.isBlank()) {
            return false;
        }

        if (password.length() < 6) {
            return false;
        }

        if (!password.matches("^(?=.*[a-zA-Z])(?=.*\\d).{6,}$")) {
            return false;
        }

        return true;
    }
}
