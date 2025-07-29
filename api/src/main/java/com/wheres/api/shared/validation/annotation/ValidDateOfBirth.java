package com.wheres.api.shared.validation.annotation;

import com.wheres.api.shared.validation.validator.DateOfBirthValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DateOfBirthValidator.class)
public @interface ValidDateOfBirth {

    String message() default "Date of birth cannot be less than 8 years and greater than 120 years.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
