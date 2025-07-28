package com.wheres.api.account.domain.entity;

import com.wheres.api.account.domain.model.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    @Test
    @DisplayName("Should create a new account with default values")
    void constructor_shouldSetDefaultValues() {
        // Given
        String username = "testuser";
        String password = "encodedPassword123";
        String firstName = "Test";
        String lastName = "User";

        // When
        Account account = new Account(username, password, firstName, lastName);

        // Then
        assertEquals(username, account.getUsername());
        assertEquals(password, account.getPassword());
        assertEquals(firstName, account.getFirstName());
        assertEquals(lastName, account.getLastName());
        assertTrue(account.getRoles().contains(Role.ROLE_USER));
        assertEquals(1, account.getRoles().size());
        assertTrue(account.isAccountNonExpired());
        assertTrue(account.isAccountNonLocked());
        assertTrue(account.isCredentialsNonExpired());
        assertTrue(account.isEnabled());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when creating account with blank username")
    void constructor_shouldThrowExceptionForBlankUsername() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Account(" ", "password", "Test", "User");
        });
    }

    @Test
    @DisplayName("Should correctly set a new encoded password")
    void setPassword_shouldUpdatePassword() {
        // Given
        Account account = new Account("user", "oldPass", "Test", "User");
        String newPassword = "newEncodedPassword456";

        // When
        account.setPassword(newPassword);

        // Then
        assertEquals(newPassword, account.getPassword());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when setting a blank password")
    void setPassword_shouldThrowExceptionForBlankPassword() {
        Account account = new Account("user", "oldPass", "Test", "User");
        assertThrows(IllegalArgumentException.class, () -> {
            account.setPassword(null);
        });
        assertThrows(IllegalArgumentException.class, () -> {
            account.setPassword("  ");
        });
    }
}
