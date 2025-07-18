package com.wheres.api.accountSecurityDetail.boundary;

import com.wheres.api.shared.validation.annotation.ValidDateOfBirth;

import java.time.LocalDate;

public record DateOfBirthRequestDTO(@ValidDateOfBirth LocalDate dateOfBirth) {

}
