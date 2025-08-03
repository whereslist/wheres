package com.wheres.api.account.application.dto;


import com.wheres.api.accountPreference.application.dto.AccountPreferenceDTO;
import com.wheres.api.accountSecurityDetail.application.dto.AccountSecurityDetailDTO;

/**
 * The AccountDTO class represents a Data Transfer Object (DTO) for account information.
 */
public record AccountDTO(
        String username,
        String firstName,
        String lastName,
        AccountSecurityDetailDTO accountSecurityDetail,
        AccountPreferenceDTO accountPreference,
        boolean isEnabled
) {
}
