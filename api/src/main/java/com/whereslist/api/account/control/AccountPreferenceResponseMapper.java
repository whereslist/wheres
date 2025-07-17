package com.whereslist.api.account.control;

import com.whereslist.api.account.boundary.AccountPreferenceDTO;
import com.whereslist.api.accountPreferece.entity.AccountPreference;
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
