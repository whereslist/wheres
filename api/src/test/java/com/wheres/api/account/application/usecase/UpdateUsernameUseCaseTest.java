package com.wheres.api.account.application.usecase;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.event.AccountUpdatedEvent;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.shared.exception.ElementAlreadyPresentException;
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

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Test suite for {@link UpdateUsernameUseCase}.
 * Focuses on verifying both successful updates and failure scenarios,
 * ensuring data integrity and correct event publishing.
 */
@ExtendWith(MockitoExtension.class)
class UpdateUsernameUseCaseTest {

    @InjectMocks
    private UpdateUsernameUseCase updateUsernameUseCase;

    @Mock
    private GetCurrentAccountUseCase getCurrentAccountUseCase;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private Account mockAccount;

    @BeforeEach
    void setUp() {
        // Create a mock account to be returned by GetCurrentAccountUseCase
        UUID id = UUID.randomUUID();
        mockAccount = new Account();
        mockAccount.setId(id);
        mockAccount.setUsername("oldusername@email.com");
        mockAccount.setFirstName("Jane");
        mockAccount.setLastName("Doe");
    }

    @Nested
    @DisplayName("Happy Path Scenarios")
    class HappyPath {

        @Test
        @DisplayName("Should update username, save account, and publish event when new username is unique")
        void execute_whenUsernameIsUnique_shouldUpdateAndPublishEvent() {
            // Arrange
            String newUsername = "newuniqueusername@email.cm";
            when(accountRepository.existsByUsername(newUsername)).thenReturn(false);
            when(getCurrentAccountUseCase.execute()).thenReturn(mockAccount);

            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
            ArgumentCaptor<AccountUpdatedEvent> eventCaptor = ArgumentCaptor.forClass(AccountUpdatedEvent.class);

            // Act
            updateUsernameUseCase.execute(newUsername);

            // Assert
            // 1. Verify repository interactions: check for existence, then save.
            verify(accountRepository).existsByUsername(newUsername);
            verify(accountRepository).save(accountCaptor.capture());
            Account savedAccount = accountCaptor.getValue();

            // 2. Verify the username was correctly updated on the account object.
            assertEquals(newUsername, savedAccount.getUsername(), "The username should be updated to the new value.");
            // Ensure other properties remain unchanged.
            assertEquals("Jane", savedAccount.getFirstName());


            // 3. Verify that the correct event was published.
            verify(eventPublisher).publishEvent(eventCaptor.capture());
            AccountUpdatedEvent publishedEvent = eventCaptor.getValue();
            assertNotNull(publishedEvent);
            assertEquals(savedAccount, publishedEvent.account(), "The event should contain the updated account.");
            assertEquals(newUsername, publishedEvent.account().getUsername(), "The account in the event should have the new username.");
        }
    }

    @Nested
    @DisplayName("Unhappy Path and Edge Case Scenarios")
    class UnhappyPath {

        @Test
        @DisplayName("Should throw ElementAlreadyPresentException if username already exists")
        void execute_whenUsernameAlreadyExists_shouldThrowException() {
            // Arrange
            String existingUsername = "existinguser@email.com";
            when(accountRepository.existsByUsername(existingUsername)).thenReturn(true);

            // Act & Assert
            assertThrows(ElementAlreadyPresentException.class, () -> {
                updateUsernameUseCase.execute(existingUsername);
            }, "Should throw ElementAlreadyPresentException for a duplicate username.");

            // Verify that no further actions were taken after the initial check.
            verify(getCurrentAccountUseCase, never()).execute();
            verify(accountRepository, never()).save(any(Account.class));
            verify(eventPublisher, never()).publishEvent(any());
        }
    }
}
