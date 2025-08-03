package com.wheres.api.account.application.dto;

import com.wheres.api.accountPreference.application.dto.AccountPreferenceDTO;

import java.util.Set;

public record UserDTO(
        String name,
        String photoUrl,
        String aliasName,
        Set<String> roles,
        AccountPreferenceDTO accountPreference
) {
}
