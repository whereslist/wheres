package com.whereslist.api.shared.validation.validator;

import com.whereslist.api.shared.validation.annotation.ValidPinCode;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PinCodeValidator implements ConstraintValidator<ValidPinCode, String> {

	@Override
	public void initialize(ValidPinCode constraintAnnotation) {
	}

	@Override
	public boolean isValid(String pinCode, ConstraintValidatorContext context) {
		if (pinCode == null || pinCode.isBlank()) {
			return false;
		}

		if (pinCode.length() < 4) {
			return false;
		}

		return pinCode.matches("\\d{4}");
	}
}
