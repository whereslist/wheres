package com.wheres.api.account.application.dto;

import com.wheres.api.shared.validation.annotation.*;
import com.whereslist.api.shared.validation.annotation.*;

import java.time.LocalDate;

public record AccountRequestDTO(boolean agrees, @ValidUsername String username, @ValidPassword String password,
                                String firstName, String lastName,
                                String countryIDNumber, @ValidDateOfBirth LocalDate dateOfBirth, String gender,
                                Long nationalityId,
                                @ValidPinCode String pinCode,
                                @ValidAlias String personAlias) {
}