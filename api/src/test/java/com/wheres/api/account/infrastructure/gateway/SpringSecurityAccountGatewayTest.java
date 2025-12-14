package com.wheres.api.account.infrastructure.gateway;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.model.CustomUserDetails;
import com.wheres.api.account.infrastructure.mapper.AccountMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SpringSecurityAccountGatewayTest {

    @InjectMocks
    private SpringSecurityAccountGateway springSecurityAccountGateway;

    @Mock
    private AccountMapper accountMapper;

    // Clear the security context before and after each test to ensure isolation
    @BeforeEach
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Should return account when principal is a valid CustomUserDetails")
    void getSessionAccount_whenPrincipalIsValid_shouldReturnAccount() {
        // Arrange
        UUID id = UUID.randomUUID();
        // 1. Create the Account domain
        Account accountDomain = new Account();
        accountDomain.setId(id);
        accountDomain.setUsername("testuser@email.com");

        // 2. Create the CustomUserDetails principal
        CustomUserDetails userDetails = new CustomUserDetails(accountDomain);

        // 3. Create a mock Authentication and set the principal
        Authentication authentication = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Act
        Optional<Account> result = springSecurityAccountGateway.getSessionAccount();

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(accountDomain);
        assertThat(result.get().getUsername()).isEqualTo("testuser@email.com");
    }

    @Test
    @DisplayName("Should return empty when no authentication is present")
    void getSessionAccount_whenNoAuthentication_shouldReturnEmpty() {
        // Arrange (SecurityContext is already cleared by setUp)

        // Act
        Optional<Account> result = springSecurityAccountGateway.getSessionAccount();

        // Assert
        assertThat(result).isNotPresent();
        verify(accountMapper, never()).toDomain(any());
    }

    @Test
    @DisplayName("Should return empty when principal is not of type CustomUserDetails")
    void getSessionAccount_whenPrincipalIsInvalidType_shouldReturnEmpty() {
        // Arrange
        // Set a principal that is just a String, not CustomUserDetails
        Authentication authentication = new UsernamePasswordAuthenticationToken("anonymousUser", null);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Act
        Optional<Account> result = springSecurityAccountGateway.getSessionAccount();

        // Assert
        assertThat(result).isNotPresent();
        verify(accountMapper, never()).toDomain(any());
    }
}
