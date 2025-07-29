package com.wheres.api.shared.validation.validator;

import com.wheres.api.shared.validation.annotation.ValidDay;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DayValidator implements ConstraintValidator<ValidDay, Integer> {

    @Override
    public void initialize(ValidDay constraintAnnotation) {
    }

    @Override
    public boolean isValid(Integer day, ConstraintValidatorContext context) {
        if (day == null) {
            return true;
        }
        return day >= 1 && day <= 7;
    }

}
