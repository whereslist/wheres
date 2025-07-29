package com.wheres.api.account.application.usecase;

import com.wheres.api.account.application.dto.NewAccountDTO;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.nationality.application.usecase.FindNationalityByIdUseCase;
import com.wheres.api.nationality.domain.entity.Nationality;
import com.wheres.api.person.domain.event.PersonSavedEvent;
import com.wheres.api.shared.exception.ElementAlreadyPresentException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateAccountUseCaseTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private FindNationalityByIdUseCase findNationalityByIdUseCase;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private CreateAccountUseCase createAccountUseCase;

    @Test
    @DisplayName("Should execute successfully and save a new account")
    void execute_shouldSaveAccount_whenUsernameDoesntExist() {
        // Given
        NewAccountDTO dto = new NewAccountDTO(
                true,
                "username123",
                "password123",
                "Pedro",
                "Lucas",
                LocalDate.of(2000, 1, 1),
                "M",
                1L,
                "1234",
                "newbie"
        );

        when(accountRepository.existsByUsername(dto.username())).thenReturn(false);
        when(passwordEncoder.encode(dto.password())).thenReturn("encodedPassword");
        when(findNationalityByIdUseCase.execute(any(Long.class))).thenReturn(new Nationality());

        // When
        createAccountUseCase.execute(dto);

        // Then
        verify(accountRepository, times(1)).save(any());
        verify(passwordEncoder, times(1)).encode("password123");
        verify(eventPublisher, times(1)).publishEvent(any(PersonSavedEvent.class));
    }

    @Test
    @DisplayName("Should create Account with associated Person and SecurityDetail correctly")
    void execute_shouldBuildAccountWithAllChildEntities() {
        // Given
        NewAccountDTO dto = new NewAccountDTO(
                true,
                "username123",
                "password123",
                "First",
                "Last",
                LocalDate.of(2000, 1, 1),
                "M",
                1L,
                "1234",
                "newbie"
        );
        // Mocks
        when(accountRepository.existsByUsername(dto.username())).thenReturn(false);
        when(passwordEncoder.encode(dto.password())).thenReturn("encodedPassword");
        when(findNationalityByIdUseCase.execute(any(Long.class))).thenReturn(new Nationality());

        ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);

        // When
        createAccountUseCase.execute(dto);

        // Then
        verify(accountRepository).save(accountCaptor.capture());

        Account savedAccount = accountCaptor.getValue();

        assertNotNull(savedAccount, "The saved account must not be null.");

        assertNotNull(savedAccount.getPerson(),
                "Associated Person entity cannot be null."
        );
        assertEquals("First", savedAccount.getPerson().getName(),
                "The person's name does not match the DTO."
        );
        assertNotNull(savedAccount.getPerson().getAlias(),
                "The person's alias must not be null."
        );
        assertEquals("newbie", savedAccount.getPerson().getAlias().getAliasName(),
                "The person's alias does not match the DTO."
        );

        assertNotNull(savedAccount.getAccountSecurityDetail(),
                "The AccountSecurityDetail entity must not be null."
        );

        assertEquals(savedAccount, savedAccount.getPerson().getAccount(),
                "The back reference from Person to Account must be established."
        );
        assertEquals(savedAccount, savedAccount.getAccountSecurityDetail().getAccount(),
                "The back reference from SecurityDetail to Account must be established."
        );
    }

    @Test
    @DisplayName("Should throw ElementAlreadyPresentException when username already exists")
    void execute_shouldThrowException_whenUsernameExists() {
        // Given
        NewAccountDTO dto = new NewAccountDTO(
                true,
                "existinguser123",
                "password123",
                "New",
                "User",
                LocalDate.of(2000, 1, 1),
                "M",
                1L,
                "1234",
                "newbie"
        );
        when(accountRepository.existsByUsername("existinguser123")).thenReturn(true);

        // When & Then
        assertThrows(ElementAlreadyPresentException.class, () -> {
            createAccountUseCase.execute(dto);
        });

        verify(accountRepository, never()).save(any());
    }
}