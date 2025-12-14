package com.wheres.api.account.application.usecase;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.shared.exception.AccountNotFoundException;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

/**
 * Test suite for {@link DeleteAccountUseCase}.
 * Ensures that the current user's account is correctly identified and deleted.
 */
@ExtendWith(MockitoExtension.class)
class DeleteAccountUseCaseTest {

    @InjectMocks
    private DeleteAccountUseCase deleteAccountUseCase;

    @Mock
    private GetCurrentAccountUseCase getCurrentAccountUseCase;

    @Mock
    private AccountRepository accountRepository;

    private Account mockAccount;
    private static final UUID MOCK_ACCOUNT_ID = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        mockAccount = new Account();
        mockAccount.setId(MOCK_ACCOUNT_ID);
        mockAccount.setUsername("user_to_be_deleted");
    }

    @Nested
    @DisplayName("Account Deletion Scenarios")
    class AccountDeletion {

        @Test
        @DisplayName("Should fetch the current account and delete it by its ID")
        void execute_whenAccountExists_shouldDeleteAccount() {
            // Arrange
            when(getCurrentAccountUseCase.execute()).thenReturn(mockAccount);
            // Since deleteById returns void, we don't need to mock a return value.
            // Mockito will do nothing by default, which is what we want.

            ArgumentCaptor<UUID> idCaptor = ArgumentCaptor.forClass(UUID.class);

            // Act
            deleteAccountUseCase.execute();

            // Assert
            // 1. Verify that we first tried to get the current user.
            verify(getCurrentAccountUseCase).execute();

            // 2. Verify that the deleteById method was called on the repository.
            verify(accountRepository).deleteById(idCaptor.capture());

            // 3. Assert that the ID passed to deleteById was the correct one.
            UUID capturedId = idCaptor.getValue();
            assertEquals(MOCK_ACCOUNT_ID, capturedId, "The ID passed for deletion should match the current account's ID.");
        }

        @Test
        @DisplayName("Should propagate AccountNotFoundException if no account is found")
        void execute_whenNoAccountFound_shouldThrowExceptionAndNotDelete() {
            // Arrange
            when(getCurrentAccountUseCase.execute()).thenThrow(new AccountNotFoundException());

            // Act & Assert
            // 1. Assert that the specific exception is thrown by the use case.
            assertThrows(AccountNotFoundException.class, () -> {
                deleteAccountUseCase.execute();
            }, "Should propagate AccountNotFoundException when the user is not found.");

            // 2. Verify that the delete operation was never called.
            verify(accountRepository, never()).deleteById(any(UUID.class));
        }
    }
}
