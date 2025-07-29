package com.whereslist.api.accountSecurityDetail.boundary;

import com.whereslist.api.shared.validation.annotation.ValidDateOfBirth;

import java.time.LocalDate;

public record DateOfBirthRequestDTO(@ValidDateOfBirth LocalDate dateOfBirth) {

}
