package com.wheres.api.account.application.usecase;

import com.wheres.api.account.application.dto.UpdateAccountDetailsDTO;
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

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

/**
 * Test suite for {@link UpdateAccountDetailsUseCase}.
 * Verifies that account details are updated correctly based on the provided DTO,
 * handling full, partial, and no-op updates gracefully.
 */
@ExtendWith(MockitoExtension.class)
class UpdateAccountDetailsUseCaseTest {

    @InjectMocks
    private UpdateAccountDetailsUseCase updateAccountDetailsUseCase;

    @Mock
    private GetCurrentAccountUseCase getCurrentAccountUseCase;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @BeforeEach
    void setUp() {
        UUID id = UUID.randomUUID();
        var mockAccount = new Account();
        mockAccount.setId(id);
        mockAccount.setFirstName("InitialFirstName");
        mockAccount.setLastName("InitialLastName");
        mockAccount.setUsername("testuser@email.com");

        // Common arrangement: the use case will always need the current account.
        when(getCurrentAccountUseCase.execute()).thenReturn(mockAccount);
    }

    @Nested
    @DisplayName("Account Details Update Scenarios")
    class DetailsUpdate {

        @Test
        @DisplayName("Should update both first and last name when both are provided")
        void execute_whenAllDetailsProvided_shouldUpdateAll() {
            // Arrange
            var dto = new UpdateAccountDetailsDTO("NewFirstName", "NewLastName");
            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);

            // Act
            updateAccountDetailsUseCase.execute(dto);

            // Assert
            verify(accountRepository).save(accountCaptor.capture());
            Account savedAccount = accountCaptor.getValue();

            assertEquals("NewFirstName", savedAccount.getFirstName());
            assertEquals("NewLastName", savedAccount.getLastName());

            verify(eventPublisher).publishEvent(any(AccountUpdatedEvent.class));
        }

        @Test
        @DisplayName("Should update only first name when only first name is provided")
        void execute_whenOnlyFirstNameProvided_shouldUpdateOnlyFirstName() {
            // Arrange
            var dto = new UpdateAccountDetailsDTO("NewFirstName", null);
            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);

            // Act
            updateAccountDetailsUseCase.execute(dto);

            // Assert
            verify(accountRepository).save(accountCaptor.capture());
            Account savedAccount = accountCaptor.getValue();

            assertEquals("NewFirstName", savedAccount.getFirstName(), "First name should be updated.");
            assertEquals("InitialLastName", savedAccount.getLastName(), "Last name should remain unchanged.");

            verify(eventPublisher).publishEvent(any(AccountUpdatedEvent.class));
        }

        @Test
        @DisplayName("Should update only last name when only last name is provided")
        void execute_whenOnlyLastNameProvided_shouldUpdateOnlyLastName() {
            // Arrange
            var dto = new UpdateAccountDetailsDTO(null, "NewLastName");
            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);

            // Act
            updateAccountDetailsUseCase.execute(dto);

            // Assert
            verify(accountRepository).save(accountCaptor.capture());
            Account savedAccount = accountCaptor.getValue();

            assertEquals("InitialFirstName", savedAccount.getFirstName(), "First name should remain unchanged.");
            assertEquals("NewLastName", savedAccount.getLastName(), "Last name should be updated.");

            verify(eventPublisher).publishEvent(any(AccountUpdatedEvent.class));
        }

        @Test
        @DisplayName("Should not change any details when DTO fields are null")
        void execute_whenNoDetailsProvided_shouldNotChangeAccount() {
            // Arrange
            var dto = new UpdateAccountDetailsDTO(null, null);
            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);

            // Act
            updateAccountDetailsUseCase.execute(dto);

            // Assert
            verify(accountRepository).save(accountCaptor.capture());
            Account savedAccount = accountCaptor.getValue();

            assertEquals("InitialFirstName", savedAccount.getFirstName(), "First name should remain unchanged.");
            assertEquals("InitialLastName", savedAccount.getLastName(), "Last name should remain unchanged.");

            // The event is still published, which is the expected behavior of the current implementation.
            verify(eventPublisher).publishEvent(any(AccountUpdatedEvent.class));
        }

        @Test
        @DisplayName("Should publish an event with the updated account data")
        void execute_shouldPublishEventWithCorrectData() {
            // Arrange
            var dto = new UpdateAccountDetailsDTO("FinalFirstName", "FinalLastName");
            ArgumentCaptor<AccountUpdatedEvent> eventCaptor = ArgumentCaptor.forClass(AccountUpdatedEvent.class);

            // Act
            updateAccountDetailsUseCase.execute(dto);

            // Assert
            verify(eventPublisher).publishEvent(eventCaptor.capture());
            AccountUpdatedEvent publishedEvent = eventCaptor.getValue();

            assertNotNull(publishedEvent);
            assertEquals("FinalFirstName", publishedEvent.account().getFirstName());
            assertEquals("FinalLastName", publishedEvent.account().getLastName());
        }
    }
}
