package com.wheres.api.shared.validation.annotation;

import com.wheres.api.shared.validation.validator.AliasValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AliasValidator.class)
public @interface ValidAlias {

    String message() default "The alias name must contain only letters, numbers, hyphens, underscores and dots";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
