package com.wheres.api.accountPreference.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.accountPreference.application.dto.UpdateAccountPreferenceRequestDTO;
import com.wheres.api.accountPreference.domain.entity.AccountPreference;
import com.wheres.api.language.application.usecase.FindLanguageByLanguageCodeUseCase;
import com.wheres.api.language.domain.entity.Language;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateAccountPreferenceUseCaseTest {

    @InjectMocks
    private UpdateAccountPreferenceUseCase updateAccountPreferenceUseCase;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private GetCurrentAccountUseCase getCurrentAccountUseCase;

    @Mock
    private FindLanguageByLanguageCodeUseCase findLanguageByLanguageCodeUseCase;

    private Account mockAccount;
    private AccountPreference mockPreference;
    private Language initialLanguage;
    private Language newLanguage;

    @BeforeEach
    void setUp() {
        initialLanguage = new Language();
        initialLanguage.setLanguageCode("en-US");
        initialLanguage.setLanguageName("English");

        newLanguage = new Language();
        newLanguage.setLanguageCode("pt-BR");
        newLanguage.setLanguageName("Português");

        mockPreference = new AccountPreference();
        mockPreference.setId(1L);
        mockPreference.setLanguage(initialLanguage);

        mockAccount = new Account();
        mockAccount.setId(UUID.randomUUID());
        mockAccount.setAccountPreference(mockPreference);

        // Common arrangement for all tests
        when(getCurrentAccountUseCase.execute()).thenReturn(mockAccount);
    }

    @Nested
    @DisplayName("Account Preference Update Scenarios")
    class PreferenceUpdate {

        @Test
        @DisplayName("Should update language when a valid language code is provided")
        void execute_whenLanguageCodeIsProvided_shouldUpdateLanguageAndSave() {
            // Arrange
            String newLanguageCode = "pt-BR";
            var dto = new UpdateAccountPreferenceRequestDTO(newLanguageCode);
            when(findLanguageByLanguageCodeUseCase.execute(newLanguageCode)).thenReturn(newLanguage);
            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);

            // Act
            updateAccountPreferenceUseCase.execute(dto);

            // Assert
            // 1. Verify that the new language was fetched.
            verify(findLanguageByLanguageCodeUseCase).execute(newLanguageCode);

            // 2. Verify that the account was saved and capture it.
            verify(accountRepository).save(accountCaptor.capture());
            Account savedAccount = accountCaptor.getValue();
            AccountPreference updatedPreference = savedAccount.getAccountPreference();

            // 3. Assert that the language was correctly updated.
            assertEquals(newLanguage, updatedPreference.getLanguage(), "The language should be updated to the new one.");
            assertEquals("pt-BR", updatedPreference.getLanguageCode());
        }

        @Test
        @DisplayName("Should not change language when language code is null")
        void execute_whenLanguageCodeIsNull_shouldNotChangeLanguage() {
            // Arrange
            var dto = new UpdateAccountPreferenceRequestDTO(null);
            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);

            // Act
            updateAccountPreferenceUseCase.execute(dto);

            // Assert
            // 1. Verify that the find language use case was NEVER called.
            verify(findLanguageByLanguageCodeUseCase, never()).execute(anyString());

            // 2. Verify that the account was still saved.
            verify(accountRepository).save(accountCaptor.capture());
            Account savedAccount = accountCaptor.getValue();
            AccountPreference notUpdatedPreference = savedAccount.getAccountPreference();

            // 3. Assert that the language remained the initial one.
            assertEquals(initialLanguage, notUpdatedPreference.getLanguage(), "The language should not have changed.");
            assertEquals("en-US", notUpdatedPreference.getLanguageCode());
        }
    }
}
