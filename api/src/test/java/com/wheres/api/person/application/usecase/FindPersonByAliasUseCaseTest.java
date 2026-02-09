package com.wheres.api.person.application.usecase;

import com.wheres.api.account.domain.entity.Account; // Added missing import
import com.wheres.api.account.domain.gateway.AccountGateway; // Added missing import
import com.wheres.api.person.application.dto.PersonOutput;
import com.wheres.api.follow.domain.entity.TargetType; // Added missing import
import com.wheres.api.follow.domain.repository.FollowRepository; // Added missing import
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.junit.jupiter.api.BeforeEach; // Added missing import
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any; // Added missing static import
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindPersonByAliasUseCaseTest {

    @InjectMocks
    private FindPersonByAliasUseCase findPersonByAliasUseCase;

    @Mock
    private PersonRepository personRepository;

    @Mock
    private AccountGateway accountGateway; // Added mock

    @Mock
    private FollowRepository followRepository; // Added mock

    private Account mockAccount;
    private Person mockPerson;

    @BeforeEach
    void setUp() {
        mockPerson = new Person();
        mockPerson.setId(UUID.randomUUID());
        mockAccount = new Account();
        mockAccount.setId(UUID.randomUUID());
        mockAccount.setPerson(mockPerson);
        // Moved accountGateway.getSessionAccount() stubbing to where it's needed
    }

    @Nested
    @DisplayName("Person Find By Alias Scenarios")
    class FindByAlias {

        @Test
        @DisplayName("Should return person when alias exists")
        void execute_whenAliasExists_shouldReturnPerson() {
            // Arrange
            String aliasName = "existing_alias";
            Person expectedPerson = new Person();
            expectedPerson.setId(UUID.randomUUID());
            when(personRepository.findByAliasName(aliasName)).thenReturn(Optional.of(expectedPerson));
            when(accountGateway.getSessionAccount()).thenReturn(Optional.of(mockAccount)); // Added stubbing
            when(followRepository.findByFollowerAndTarget(any(UUID.class), any(TargetType.class), any(UUID.class))).thenReturn(Optional.empty()); // Added stubbing

            // Act
            PersonOutput output = findPersonByAliasUseCase.execute(aliasName);

            // Assert
            assertNotNull(output);
            assertEquals(expectedPerson, output.person());
            verify(personRepository).findByAliasName(aliasName);
        }

        @Test
        @DisplayName("Should throw RecordNotFoundException when alias does not exist")
        void execute_whenAliasDoesNotExist_shouldThrowException() {
            // Arrange
            String aliasName = "non_existent_alias";
            when(personRepository.findByAliasName(aliasName)).thenReturn(Optional.empty());

            // Act & Assert
            assertThrows(RecordNotFoundException.class, () -> {
                findPersonByAliasUseCase.execute(aliasName);
            });

            verify(personRepository).findByAliasName(aliasName);
        }
    }
}
