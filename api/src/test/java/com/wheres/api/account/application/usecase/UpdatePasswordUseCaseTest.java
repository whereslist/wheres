package com.wheres.api.account.application.usecase;

import com.wheres.api.account.application.dto.NewPasswordDTO;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.event.AccountUpdatedEvent;
import com.wheres.api.account.domain.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Test suite for {@link UpdatePasswordUseCase}.
 * This test ensures that the password is correctly encoded and updated,
 * and that the corresponding event is published.
 */
@ExtendWith(MockitoExtension.class)
class UpdatePasswordUseCaseTest {

    @InjectMocks
    private UpdatePasswordUseCase updatePasswordUseCase;

    @Mock
    private GetCurrentAccountUseCase getCurrentAccountUseCase;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private Account mockAccount;

    @BeforeEach
    void setUp() {
        UUID id = UUID.randomUUID();
        mockAccount = new Account();
        mockAccount.setId(id);
        mockAccount.setUsername("test_user");
        mockAccount.setPassword("old_encoded_password");
    }

    @Nested
    @DisplayName("Password Update Scenarios")
    class PasswordUpdate {

        @Test
        @DisplayName("Should encode new password, save account, and publish event")
        void execute_shouldEncodeAndSaveNewPassword() {
            // Arrange
            String newPassword = "newStrongPassword123";
            String newEncodedPassword = "encoded_newStrongPassword123";
            NewPasswordDTO newPasswordDTO = new NewPasswordDTO(newPassword);

            when(getCurrentAccountUseCase.execute()).thenReturn(mockAccount);
            when(passwordEncoder.encode(newPassword)).thenReturn(newEncodedPassword);

            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
            ArgumentCaptor<AccountUpdatedEvent> eventCaptor = ArgumentCaptor.forClass(AccountUpdatedEvent.class);

            // Act
            updatePasswordUseCase.execute(newPasswordDTO);

            // Assert
            // 1. Verify that the password encoder was called with the plain text password.
            verify(passwordEncoder).encode(newPassword);

            // 2. Verify that the repository's save method was called and capture the account.
            verify(accountRepository).save(accountCaptor.capture());
            Account savedAccount = accountCaptor.getValue();

            // 3. Assert that the password on the saved account is the new ENCODED password.
            assertEquals(newEncodedPassword, savedAccount.getPassword(), "The password should be updated to the new encoded value.");
            assertEquals(mockAccount.getId(), savedAccount.getId(), "The account ID should remain the same.");

            // 4. Verify that the event publisher was called and capture the event.
            verify(eventPublisher).publishEvent(eventCaptor.capture());
            AccountUpdatedEvent publishedEvent = eventCaptor.getValue();

            // 5. Assert that the event contains the account with the updated, encoded password.
            assertNotNull(publishedEvent);
            assertEquals(savedAccount, publishedEvent.account(), "The event should contain the updated account.");
            assertEquals(newEncodedPassword, publishedEvent.account().getPassword(), "The account in the event should have the new encoded password.");
        }
    }
}
