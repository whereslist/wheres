package com.wheres.api.account.infrastructure.persistence;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.infrastructure.mapper.AccountMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(AccountMapper.class) // Precisamos do Mapper para a conversão
class JpaAccountRepositoryTest {

    @Autowired
    private SpringDataAccountRepository springDataAccountRepository;

    @Autowired
    private AccountMapper accountMapper;

    @Test
    @DisplayName("Should find an account by username if it exists")
    void findByUsername_shouldReturnAccount_whenExists() {
        // Given
        AccountEntity entity = new AccountEntity();
        entity.setUsername("testuser");
        entity.setPassword("password");
        entity.setFirstName("Test");
        // ... set other required fields to avoid NotNull constraints
        entity.setAccountNonExpired(true);
        entity.setAccountNonLocked(true);
        entity.setCredentialsNonExpired(true);
        entity.setEnabled(true);

        springDataAccountRepository.save(entity);

        // When
        Optional<Account> foundAccount = springDataAccountRepository.findByUsername("testuser")
                .map(accountMapper::toDomain);

        // Then
        assertTrue(foundAccount.isPresent());
        assertEquals("testuser", foundAccount.get().getUsername());
    }

    @Test
    @DisplayName("Should return empty optional when finding by a non-existent username")
    void findByUsername_shouldReturnEmpty_whenNotExists() {
        // When
        Optional<AccountEntity> foundEntity = springDataAccountRepository.findByUsername("nonexistent");

        // Then
        assertFalse(foundEntity.isPresent());
    }
}