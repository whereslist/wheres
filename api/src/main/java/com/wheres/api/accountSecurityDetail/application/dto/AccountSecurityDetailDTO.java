package com.wheres.api.accountSecurityDetail.application.dto;

import com.wheres.api.nationality.application.dto.NationalityDTO;
import com.wheres.api.shared.enumerator.Gender;

import java.io.Serializable;
import java.time.LocalDate;

public record AccountSecurityDetailDTO(
        LocalDate dateOfBirth,
        Gender gender,
        NationalityDTO nationality
) implements Serializable {
}
