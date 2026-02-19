package com.wheres.api.shared.validation.validator;

import com.wheres.api.shared.validation.annotation.ValidAlias;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AliasValidator implements ConstraintValidator<ValidAlias, String> {

    @Override
    public void initialize(ValidAlias constraintAnnotation) {
    }

    @Override
    public boolean isValid(String alias, ConstraintValidatorContext context) {
        return alias == null || (alias.matches("^[\\p{L}\\p{N}_\\-\\.]+$") && alias.matches(".*[\\p{L}\\p{N}].*"));
    }
}