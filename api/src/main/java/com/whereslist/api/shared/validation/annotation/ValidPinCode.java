package com.whereslist.api.shared.validation.annotation;

import com.whereslist.api.shared.validation.validator.PinCodeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PinCodeValidator.class)
public @interface ValidPinCode {

	String message() default "The pin code must contain exactly four digits";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};
}