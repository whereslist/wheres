package com.wheres.api.account.application.usecase;

import com.wheres.api.account.domain.gateway.AccountGateway;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.shared.exception.AccountNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetCurrentAccountUseCaseTest {

    @InjectMocks
    private GetCurrentAccountUseCase getCurrentAccountUseCase;

    @Mock
    private AccountGateway accountGateway;

    @Nested
    @DisplayName("Get Current Account Scenarios")
    class GetCurrentAccount {

        @Test
        @DisplayName("Should return account when gateway finds a session account")
        void execute_whenAccountExistsInSession_shouldReturnAccount() {
            // Arrange
            UUID id = UUID.randomUUID();
            Account expectedAccount = new Account();
            expectedAccount.setId(id);
            expectedAccount.setUsername("current_user");

            when(accountGateway.getSessionAccount()).thenReturn(Optional.of(expectedAccount));

            // Act
            Account actualAccount = getCurrentAccountUseCase.execute();

            // Assert
            assertNotNull(actualAccount);
            assertEquals(expectedAccount, actualAccount);
        }

        @Test
        @DisplayName("Should throw AccountNotFoundException when gateway returns empty")
        void execute_whenNoAccountInSession_shouldThrowException() {
            // Arrange
            when(accountGateway.getSessionAccount()).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(AccountNotFoundException.class, () -> {
                getCurrentAccountUseCase.execute();
            }, "Should throw AccountNotFoundException when no account is found in the session.");
        }
    }
}
