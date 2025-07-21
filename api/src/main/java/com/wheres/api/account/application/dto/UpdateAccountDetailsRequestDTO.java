package com.wheres.api.account.application.dto;

import org.hibernate.validator.constraints.Length;

public record UpdateAccountDetailsRequestDTO(
        @Length(min = 1, max = 30)
        String firstName,
        @Length(max = 30)
        String lastName
) {
}
