package com.wheres.api.accountPreferece.infrastructure.presenter;

import com.wheres.api.accountPreferece.application.dto.AccountPreferenceResponseDTO;
import com.wheres.api.accountPreferece.domain.entity.AccountPreference;
import org.springframework.stereotype.Component;

@Component
public class AccountPreferencePresenter {

    public AccountPreferenceResponseDTO toDTO(AccountPreference accountPreference) {
        if (accountPreference == null) {
            return null;
        }
        return new AccountPreferenceResponseDTO(
                accountPreference.getLanguage().getLanguageCode(),
                accountPreference.getLanguage().getLanguageName()
        );
    }
}
