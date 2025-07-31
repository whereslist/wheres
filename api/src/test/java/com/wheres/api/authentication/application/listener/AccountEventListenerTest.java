package com.wheres.api.authentication.application.listener;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.event.AccountUpdatedEvent;
import com.wheres.api.authentication.application.usecase.RefreshUserDetailsInAllSessionsUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AccountEventListenerTest {

    @Mock
    private RefreshUserDetailsInAllSessionsUseCase refreshUseCase;

    @InjectMocks
    private AccountEventListener eventListener;

    @Test
    @DisplayName("Should call RefreshUseCase when an AccountUpdatedEvent is received")
    void handlePersonSavedEvent_shouldCallRefreshUseCase() {
        // Arrange
        Account account = new Account(
                "testuser",
                "password123",
                "First",
                "Last"
        );
        AccountUpdatedEvent event = new AccountUpdatedEvent(account);

        // Act
        eventListener.handlePersonSavedEvent(event);

        // Assert
        verify(refreshUseCase, times(1)).execute("testuser");
    }
}