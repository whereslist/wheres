package com.wheres.api.authentication.infrastructure.gateway;

import com.wheres.api.account.application.port.CustomUserDetailsPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.session.Session;
import org.springframework.session.data.redis.RedisIndexedSessionRepository;

import java.util.Map;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SpringSessionManagerGatewayTest {

    @Mock
    private RedisIndexedSessionRepository sessionRepository;
    @Mock
    private CustomUserDetailsPort userDetailsRepository;

    @InjectMocks
    private SpringSessionManagerGateway sessionManagerGateway;

    @Test
    @DisplayName("Should delete all user sessions on logout")
    void logoutAllUserSessions_shouldDeleteAllUserSessions() {
        // Arrange
        String username = "testuser@email.com";
        String sessionId1 = "session1";
        String sessionId2 = "session2";

        Map<String, Session> mockSessions = Map.of(
                sessionId1, mock(Session.class),
                sessionId2, mock(Session.class)
        );

        doReturn(mockSessions).when(sessionRepository).findByPrincipalName(username);

        // Act
        sessionManagerGateway.logoutAllUserSessions(username);

        // Assert
        verify(sessionRepository, times(1)).deleteById(sessionId1);
        verify(sessionRepository, times(1)).deleteById(sessionId2);
    }
}