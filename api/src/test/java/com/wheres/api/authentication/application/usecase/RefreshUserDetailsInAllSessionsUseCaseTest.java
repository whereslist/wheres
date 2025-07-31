package com.wheres.api.authentication.application.usecase;

import com.wheres.api.authentication.application.gateway.SessionManagerGateway;
import com.wheres.api.shared.exception.RecordNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshUserDetailsInAllSessionsUseCaseTest {

    @Mock
    private SessionManagerGateway sessionManagerGateway;

    @InjectMocks
    private RefreshUserDetailsInAllSessionsUseCase refreshUserDetailsInAllSessionsUseCase;

    @Test
    @DisplayName("Should call SessionManagerGateway when the username is valid")
    void execute_withValidUsername_shouldCallGateway() {
        // Arrange
        String validUsername = "testuser";

        doNothing().when(sessionManagerGateway).refreshUserDetailsInAllSessions(validUsername);

        // Act
        refreshUserDetailsInAllSessionsUseCase.execute(validUsername);

        // Assert
        verify(sessionManagerGateway, times(1)).refreshUserDetailsInAllSessions(validUsername);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    @DisplayName("Should throw RecordNotFoundException when the username is invalid (empty or blank)")
    void execute_withInvalidUsername_shouldThrowException(String invalidUsername) {
        // Act & Assert
        assertThrows(RecordNotFoundException.class, () -> {
            refreshUserDetailsInAllSessionsUseCase.execute(invalidUsername);
        });

        verify(sessionManagerGateway, never()).refreshUserDetailsInAllSessions(anyString());
    }

    @Test
    @DisplayName("Should throw RecordNotFoundException when username is null")
    void execute_withNullUsername_shouldThrowException() {
        // Act & Assert
        assertThrows(RecordNotFoundException.class, () -> {
            refreshUserDetailsInAllSessionsUseCase.execute(null);
        });

        verify(sessionManagerGateway, never()).refreshUserDetailsInAllSessions(anyString());
    }
}