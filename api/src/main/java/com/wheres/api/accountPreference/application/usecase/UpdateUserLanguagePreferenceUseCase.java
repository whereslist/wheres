package com.wheres.api.accountPreference.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.authentication.application.usecase.IsUserAuthenticatedUseCase;
import com.wheres.api.language.application.usecase.FindLanguageByLanguageCodeUseCase;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case to update the language preference for the currently authenticated user.
 * If no user is authenticated, it does nothing.
 */
@Service
public class UpdateUserLanguagePreferenceUseCase {

    private static final Logger log = LoggerFactory.getLogger(UpdateUserLanguagePreferenceUseCase.class);

    private final AccountRepository accountRepository;
    private final GetCurrentAccountUseCase getCurrentAccountUseCase;
    private final FindLanguageByLanguageCodeUseCase findLanguageByLanguageCodeUseCase;
    private final IsUserAuthenticatedUseCase isUserAuthenticatedUseCase;

    public UpdateUserLanguagePreferenceUseCase(AccountRepository accountRepository,
                                               GetCurrentAccountUseCase getCurrentAccountUseCase,
                                               FindLanguageByLanguageCodeUseCase findLanguageByLanguageCodeUseCase,
                                               IsUserAuthenticatedUseCase isUserAuthenticatedUseCase) {
        this.accountRepository = accountRepository;
        this.getCurrentAccountUseCase = getCurrentAccountUseCase;
        this.findLanguageByLanguageCodeUseCase = findLanguageByLanguageCodeUseCase;
        this.isUserAuthenticatedUseCase = isUserAuthenticatedUseCase;
    }

    /**
     * Executes the language preference update.
     * It checks if a user is authenticated. If so, it updates their language preference.
     * Otherwise, it completes silently.
     *
     * @param languageCode The new language code.
     */
    @Transactional
    public void execute(String languageCode) {
        if (!isUserAuthenticatedUseCase.execute()) {
            return;
        }

        try {
            Account account = getCurrentAccountUseCase.execute();
            var preferences = account.getAccountPreference();
            var language = findLanguageByLanguageCodeUseCase.execute(languageCode);

            preferences.setLanguage(language);
            accountRepository.save(account);
        } catch (Exception e) {
            log.error("Could not update the language preference for the authenticated user.", e);
        }
    }
}
