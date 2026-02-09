package com.wheres.api.person.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.event.AccountUpdatedEvent;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.upload.application.dto.FileInput;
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
import org.springframework.context.ApplicationEventPublisher;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UploadPersonPhotoUseCaseTest {

    @InjectMocks
    private UploadPersonPhotoUseCase uploadPersonPhotoUseCase;

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private StorageGateway storageGateway;
    @Mock
    private GetCurrentAccountUseCase getCurrentAccountUseCase;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    private Account mockAccount;
    private Person mockPerson;

    @BeforeEach
    void setUp() {
        mockPerson = new Person();
        mockPerson.setId(UUID.randomUUID()); // Added ID for mockPerson
        mockAccount = new Account();
        mockAccount.setId(UUID.randomUUID());
        mockAccount.setPerson(mockPerson);

        // Moved accountRepository.save stubbing to where it's needed
    }

    @Nested
    @DisplayName("Photo Upload Scenarios")
    class PhotoUpload {

        @Test
        @DisplayName("Should upload new photo when person has no previous photo")
        void execute_whenNoPreviousPhoto_shouldUploadNewPhoto() {
            // Arrange
            when(getCurrentAccountUseCase.execute()).thenReturn(mockAccount);

            InputStream inputStream = new ByteArrayInputStream("test data".getBytes());
            FileInput fileInput = new FileInput(inputStream, "photo.jpg", "image/jpeg");
            String newPhotoPath = "persons/1/profile-photos/photo.jpg";

            when(storageGateway.uploadFile(any(), any())).thenReturn(newPhotoPath);
            // Mock accountRepository.save to return the passed Account object with updated Person
            when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
                Account account = invocation.getArgument(0);
                if (account.getPerson() != null && account.getPerson().getId() == null) {
                    account.getPerson().setId(UUID.randomUUID());
                }
                return account;
            });
            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);

            // Act
            Person resultPerson = uploadPersonPhotoUseCase.execute(fileInput);

            // Assert
            verify(storageGateway, never()).deleteFile(anyString());
            verify(storageGateway).uploadFile(eq(fileInput), any());
            verify(accountRepository).save(accountCaptor.capture());
            verify(eventPublisher).publishEvent(any(AccountUpdatedEvent.class));

            assertEquals(newPhotoPath, accountCaptor.getValue().getPerson().getPhotoUrl());
            assertEquals(mockPerson, resultPerson);
        }

        @Test
        @DisplayName("Should delete old photo and upload new one when person has previous photo")
        void execute_whenPreviousPhotoExists_shouldDeleteOldAndUploadNew() {
            // Arrange
            when(getCurrentAccountUseCase.execute()).thenReturn(mockAccount);
            String oldPhotoPath = "persons/1/profile-photos/old_photo.jpg";
            mockPerson.setPhotoUrl(oldPhotoPath);

            InputStream inputStream = new ByteArrayInputStream("new data".getBytes());
            FileInput fileInput = new FileInput(inputStream, "new_photo.png", "image/png");
            String newPhotoPath = "persons/1/profile-photos/new_photo.png";

            when(storageGateway.uploadFile(any(), any())).thenReturn(newPhotoPath);
            // Mock accountRepository.save to return the passed Account object with updated Person
            when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
                Account account = invocation.getArgument(0);
                if (account.getPerson() != null && account.getPerson().getId() == null) {
                    account.getPerson().setId(UUID.randomUUID());
                }
                return account;
            });

            // Act
            uploadPersonPhotoUseCase.execute(fileInput);

            // Assert
            verify(storageGateway).deleteFile(oldPhotoPath);
            verify(storageGateway).uploadFile(eq(fileInput), any());
            verify(accountRepository).save(any(Account.class));
            verify(eventPublisher).publishEvent(any(AccountUpdatedEvent.class));
        }

        @Test
        @DisplayName("Should throw exception for non-image content type")
        void execute_whenFileIsNotImage_shouldThrowException() {
            // Arrange
            InputStream inputStream = new ByteArrayInputStream("text data".getBytes());
            FileInput fileInput = new FileInput(inputStream, "document.txt", "text/plain");

            // Act & Assert
            assertThrows(IllegalArgumentException.class, () -> {
                uploadPersonPhotoUseCase.execute(fileInput);
            });

            // Verify that no interaction occurred after the initial validation.
            verify(getCurrentAccountUseCase, never()).execute();
            verify(storageGateway, never()).uploadFile(any(), any());
            verify(accountRepository, never()).save(any());
        }
    }
}
