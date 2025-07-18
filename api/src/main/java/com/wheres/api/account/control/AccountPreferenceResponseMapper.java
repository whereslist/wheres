package com.wheres.api.account.control;

import com.wheres.api.account.boundary.AccountPreferenceDTO;
import com.wheres.api.accountPreferece.entity.AccountPreference;
import org.springframework.stereotype.Component;

@Component
public class AccountPreferenceResponseMapper {

    public AccountPreferenceDTO toDTO(AccountPreference accountPreference) {
        if (accountPreference == null) {
            return null;
        }
        String languageCode = accountPreference.getLanguageEntity() != null ? accountPreference.getLanguageEntity().getLanguageCode() : null;
        return new AccountPreferenceDTO(languageCode);
    }

}
