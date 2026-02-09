package com.wheres.api.person.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.event.AccountUpdatedEvent;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.alias.application.usecase.ValidateAliasUniquenessUseCase;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.person.application.dto.UpdatePersonDetailsRequestDTO;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.event.PersonSavedEvent;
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

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdatePersonDetailsUseCaseTest {

    @InjectMocks
    private UpdatePersonDetailsUseCase updatePersonDetailsUseCase;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private GetCurrentAccountUseCase getCurrentAccountUseCase;

    @Mock
    private ValidateAliasUniquenessUseCase validateAliasUniquenessUseCase;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private Account mockAccount;
    private Person mockPerson;
    private Alias mockAlias;

    @BeforeEach
    void setUp() {
        mockAlias = new Alias();
        mockAlias.setAliasName("initial_alias");

        mockPerson = new Person();
        mockPerson.setName("Initial Name");
        mockPerson.setDescription("Initial Description");
        mockPerson.setAlias(mockAlias);

        mockAccount = new Account();
        mockAccount.setId(UUID.randomUUID());
        mockAccount.setPerson(mockPerson);

        // Common arrangement for all tests
        when(getCurrentAccountUseCase.execute()).thenReturn(mockAccount);

        // Mock accountRepository.save to return the passed Account object with updated Person
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account account = invocation.getArgument(0);
            if (account.getPerson() != null && account.getPerson().getId() == null) {
                account.getPerson().setId(UUID.randomUUID());
            }
            return account;
        });
    }

    @Nested
    @DisplayName("Person Details Update Scenarios")
    class DetailsUpdate {

        @Test
        @DisplayName("Should update all details and validate new alias")
        void execute_whenAllDetailsProvided_shouldUpdateAllAndValidateAlias() {
            // Arrange
            var dto = new UpdatePersonDetailsRequestDTO(
                    "New Name",
                    "New Description",
                    "new_alias"
            );
            doNothing().when(validateAliasUniquenessUseCase).execute("new_alias");
            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);

            // Act
            updatePersonDetailsUseCase.execute(dto);

            // Assert
            verify(validateAliasUniquenessUseCase).execute("new_alias");
            verify(accountRepository).save(accountCaptor.capture());
            Person updatedPerson = accountCaptor.getValue().getPerson();

            assertEquals("New Name", updatedPerson.getName());
            assertEquals("New Description", updatedPerson.getDescription());
            assertEquals("new_alias", updatedPerson.getAliasName());

            verify(eventPublisher).publishEvent(any(PersonSavedEvent.class));
            verify(eventPublisher).publishEvent(any(AccountUpdatedEvent.class));
        }

        @Test
        @DisplayName("Should not validate alias if it is not changed")
        void execute_whenAliasIsNotChanged_shouldNotValidateUniqueness() {
            // Arrange
            var dto = new UpdatePersonDetailsRequestDTO(
                    "New Name",
                    "New Description",
                    "initial_alias"
            );
            ArgumentCaptor<Object> eventCaptor = ArgumentCaptor.forClass(Object.class);

            // Act
            updatePersonDetailsUseCase.execute(dto);

            // Assert
            verify(validateAliasUniquenessUseCase, never()).execute(anyString());
            verify(accountRepository).save(any(Account.class));
            verify(eventPublisher, times(2)).publishEvent(eventCaptor.capture());
            List<Object> capturedEvents = eventCaptor.getAllValues();
            assertEquals(2, capturedEvents.size(), "Exactly two events should be published.");
            assertInstanceOf(PersonSavedEvent.class, capturedEvents.get(0), "The first event should be a PersonSavedEvent.");
            assertInstanceOf(AccountUpdatedEvent.class, capturedEvents.get(1), "The second event should be an AccountUpdatedEvent.");
        }

        @Test
        @DisplayName("Should update only name and description when alias is null")
        void execute_whenAliasIsNull_shouldUpdateOtherDetails() {
            // Arrange
            var dto = new UpdatePersonDetailsRequestDTO(
                    "New Name",
                    "New Description",
                    null
            );
            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);

            // Act
            updatePersonDetailsUseCase.execute(dto);

            // Assert
            verify(validateAliasUniquenessUseCase, never()).execute(anyString());
            verify(accountRepository).save(accountCaptor.capture());
            Person updatedPerson = accountCaptor.getValue().getPerson();

            assertEquals("New Name", updatedPerson.getName());
            assertEquals("New Description", updatedPerson.getDescription());
            assertEquals("initial_alias", updatedPerson.getAliasName()); // Should remain unchanged
        }
    }
}
