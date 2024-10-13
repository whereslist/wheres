package com.whereslist.api.account.boundary;

import com.whereslist.api.shared.validation.annotation.*;

import java.time.LocalDate;

public record AccountRequestDTO(boolean agrees, @ValidUsername String username, @ValidPassword String password,
                                String firstName, String lastName,
                                String countryIDNumber, @ValidDateOfBirth LocalDate dateOfBirth, String gender,
                                Long nationalityId,
                                @ValidPinCode String pinCode,
                                @ValidAlias String personAlias) {
}