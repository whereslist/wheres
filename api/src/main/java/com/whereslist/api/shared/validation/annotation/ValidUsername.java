package com.whereslist.api.shared.validation.annotation;

import com.whereslist.api.shared.validation.validator.UsernameValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UsernameValidator.class)
public @interface ValidUsername {

    String message() default "The username must contain only letters (at least one letter) and numbers (at least one number)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
