package com.wheres.api.account.infrastructure.security.adapter;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.model.CustomUserDetails;
import com.wheres.api.account.domain.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpringSecurityUserDetailsAdapterTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private SpringSecurityUserDetailsAdapter userDetailsAdapter;

    private Account accountDomain;

    @BeforeEach
    void setUp() {
        accountDomain = new Account(
                "testuser@email.com",
                "encodedPass",
                "Test"
        );
    }

    @Test
    @DisplayName("Should return UserDetails when the user is found")
    void loadUserByUsername_whenUserExists_shouldReturnUserDetails() {
        // Arrange
        when(accountRepository.findByUsername("testuser@email.com")).thenReturn(Optional.of(accountDomain));

        // Act
        UserDetails userDetails = userDetailsAdapter.loadUserByUsername("testuser@email.com");

        // Assert
        assertThat(userDetails).isNotNull();
        assertThat(userDetails).isInstanceOf(CustomUserDetails.class);
        assertThat(userDetails.getUsername()).isEqualTo("testuser@email.com");
    }

    @Test
    @DisplayName("Should throw UsernameNotFoundException when the user is not found")
    void loadUserByUsername_whenUserDoesNotExist_shouldThrowException() {
        // Arrange
        when(accountRepository.findByUsername("nonexistent@email.com")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UsernameNotFoundException.class, () -> {
            userDetailsAdapter.loadUserByUsername("nonexistent@email.com");
        });
    }
}