package com.wheres.api.accountPreference.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.authentication.application.usecase.IsUserAuthenticatedUseCase;
import com.wheres.api.language.application.usecase.FindLanguageByLanguageCodeUseCase;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

/**
 * Use case to update the language preference for the currently authenticated user.
 * If no user is authenticated, it does nothing.
 */
@Service
public class UpdateUserLanguagePreferenceUseCase {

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
            // This can happen if the token is valid but the user is not found,
            // or another issue occurs. We can log this for debugging.
            // For this logic, we just avoid breaking the request.
            System.err.println("Could not update language preference for authenticated user: " + e.getMessage());
        }
    }
}
