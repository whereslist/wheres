package com.wheres.api.accountPreferece.infrastructure.presenter;

import com.wheres.api.accountPreferece.application.dto.AccountPreferenceDTO;
import com.wheres.api.accountPreferece.domain.entity.AccountPreference;
import com.wheres.api.language.application.dto.LanguageDTO;
import org.springframework.stereotype.Component;

@Component
public class AccountPreferencePresenter {

    public AccountPreferenceDTO toDTO(AccountPreference accountPreference) {
        if (accountPreference == null) {
            return null;
        }

        LanguageDTO languageDTO = new LanguageDTO(
                accountPreference.getLanguage().getLanguageCode(),
                accountPreference.getLanguage().getLanguageName()
        );

        return new AccountPreferenceDTO(languageDTO);
    }
}
