package com.wheres.api.account.application.dto;

import com.wheres.api.accountPreferece.application.dto.AccountPreferenceResponseDTO;

import java.util.Set;

public record UserResponseDTO(String name,
                              String photoUrl,
                              String aliasName,
                              Set<String> roles,
                              AccountPreferenceResponseDTO accountPreference) {
}
