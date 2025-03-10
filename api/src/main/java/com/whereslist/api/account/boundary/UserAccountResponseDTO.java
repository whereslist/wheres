package com.whereslist.api.account.boundary;

import java.util.Set;

public record UserAccountResponseDTO(String name,
                                     String photoUrl,
                                     String aliasName,
                                     Set<String> roles,
                                     AccountPreferenceDTO accountPreference) {
}
