package com.wheres.api.accountPreference.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.accountPreference.application.dto.UpdateAccountPreferenceRequestDTO;
import com.wheres.api.language.application.usecase.FindLanguageByLanguageCodeUseCase;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateAccountPreferenceUseCase {

    private final AccountRepository accountRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final FindLanguageByLanguageCodeUseCase findLanguageByLanguageCodeUseCase;

    public UpdateAccountPreferenceUseCase(AccountRepository accountRepository,
                                          GetCurrentAccountUseCase getCurrentAccountUseCase,
                                          FindLanguageByLanguageCodeUseCase findLanguageByLanguageCodeUseCase) {
        this.accountRepository = accountRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.findLanguageByLanguageCodeUseCase = findLanguageByLanguageCodeUseCase;
    }

    @Transactional
    public void execute(UpdateAccountPreferenceRequestDTO dto) {
        var account = getCurrentAccountUseCase.execute();
        var preferences = account.getAccountPreference();

        if (dto.languageCode() != null) {
            var language = findLanguageByLanguageCodeUseCase.execute(dto.languageCode());
            preferences.setLanguage(language);
        }

        accountRepository.save(account);
    }

}
