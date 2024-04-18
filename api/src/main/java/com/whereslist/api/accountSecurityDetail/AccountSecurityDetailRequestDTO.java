package com.whereslist.api.accountSecurityDetail;

import java.io.Serializable;
import java.time.LocalDate;

public record AccountSecurityDetailRequestDTO(String countryIDNumber, LocalDate dateOfBirth, String pinCode)
		implements Serializable {
}
