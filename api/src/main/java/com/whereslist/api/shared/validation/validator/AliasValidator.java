package com.whereslist.api.shared.validation.validator;

import com.whereslist.api.shared.validation.annotation.ValidAlias;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AliasValidator implements ConstraintValidator<ValidAlias, String> {

    @Override
    public void initialize(ValidAlias constraintAnnotation) {
    }

    @Override
    public boolean isValid(String alias, ConstraintValidatorContext context) {
        if (alias == null || alias.isBlank()) {
            return false;
        }

        if (alias.isEmpty()) {
            return false;
        }

        return alias.matches("^[\\p{L}\\p{N}]+$");
    }
}