package com.wheres.api.person.application.usecase;

import com.wheres.api.person.application.dto.PersonOutput;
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

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindPersonByAliasUseCaseTest {

    @InjectMocks
    private FindPersonByAliasUseCase findPersonByAliasUseCase;

    @Mock
    private PersonRepository personRepository;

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
