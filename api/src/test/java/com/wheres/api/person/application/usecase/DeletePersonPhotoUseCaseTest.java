package com.wheres.api.person.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.event.AccountUpdatedEvent;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID; // Added missing import
import org.springframework.context.ApplicationEventPublisher;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeletePersonPhotoUseCaseTest {

    @InjectMocks
    private DeletePersonPhotoUseCase deletePersonPhotoUseCase;

    @Mock private AccountRepository accountRepository;
    @Mock private StorageGateway storageGateway;
    @Mock private GetCurrentAccountUseCase getCurrentAccountUseCase;
    @Mock private ApplicationEventPublisher eventPublisher;

    private Account mockAccount;
    private Person mockPerson;

    @BeforeEach
    void setUp() {
        mockPerson = new Person();
        mockPerson.setId(UUID.randomUUID()); // Added ID
        mockAccount = new Account();
        mockAccount.setId(UUID.randomUUID()); // Added ID
        mockAccount.setPerson(mockPerson);

        when(getCurrentAccountUseCase.execute()).thenReturn(mockAccount);
        // Moved accountRepository.save stubbing to where it's needed
    }

    @Nested
    @DisplayName("Photo Deletion Scenarios")
    class PhotoDeletion {

        @Test
        @DisplayName("Should delete photo from storage and clear URL when photo exists")
        void execute_whenPhotoExists_shouldDeleteAndClearUrl() {
            // Arrange
            String photoPath = "photos/1/existing_photo.jpg";
            mockPerson.setPhotoUrl(photoPath);
            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);

            // Mock accountRepository.save to return the passed Account object with updated Person
            when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
                Account account = invocation.getArgument(0);
                if (account.getPerson() != null && account.getPerson().getId() == null) {
                    account.getPerson().setId(UUID.randomUUID());
                }
                return account;
            });

            // Act
            deletePersonPhotoUseCase.execute();

            // Assert
            verify(storageGateway).deleteFile(photoPath);
            verify(accountRepository).save(accountCaptor.capture());
            verify(eventPublisher).publishEvent(any(AccountUpdatedEvent.class));

            assertNull(accountCaptor.getValue().getPerson().getPhotoUrl(), "The person's photo URL should be null after deletion.");
        }

        @Test
        @DisplayName("Should do nothing when person has no photo")
        void execute_whenPhotoDoesNotExist_shouldDoNothing() {
            // Arrange
            mockPerson.setPhotoUrl(null);

            // Act
            deletePersonPhotoUseCase.execute();

            // Assert
            verify(storageGateway, never()).deleteFile(anyString());
            verify(accountRepository, never()).save(any());
            verify(eventPublisher, never()).publishEvent(any());
        }

        @Test
        @DisplayName("Should do nothing when photo URL is blank")
        void execute_whenPhotoUrlIsBlank_shouldDoNothing() {
            // Arrange
            mockPerson.setPhotoUrl("   ");

            // Act
            deletePersonPhotoUseCase.execute();

            // Assert
            verify(storageGateway, never()).deleteFile(anyString());
            verify(accountRepository, never()).save(any());
            verify(eventPublisher, never()).publishEvent(any());
        }
    }
}
