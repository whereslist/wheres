package com.whereslist.api.shared.validation.annotation;

import com.whereslist.api.shared.validation.validator.DayValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = DayValidator.class)
public @interface ValidDay {
    /**
     * The default message to be used when the day is not valid.
     *
     * @return the default message
     */
    String message() default "The day must be between 1 and 7";

    /**
     * The groups the constraint belongs to.
     *
     * @return the groups
     */
    Class<?>[] groups() default {};

    /**
     * Additional payload information.
     *
     * @return the payload
     */
    Class<? extends Payload>[] payload() default {};
}
