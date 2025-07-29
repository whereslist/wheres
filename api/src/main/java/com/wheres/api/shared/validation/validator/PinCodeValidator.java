package com.wheres.api.shared.validation.validator;

import com.wheres.api.shared.validation.annotation.ValidPinCode;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PinCodeValidator implements ConstraintValidator<ValidPinCode, String> {

    @Override
    public void initialize(ValidPinCode constraintAnnotation) {
    }

    @Override
    public boolean isValid(String pinCode, ConstraintValidatorContext context) {
        return pinCode == null || pinCode.matches("\\d+");
    }
}
