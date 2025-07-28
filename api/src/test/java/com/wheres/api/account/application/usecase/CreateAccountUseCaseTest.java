package com.wheres.api.account.application.usecase;

import com.wheres.api.account.application.dto.AccountRequestDTO;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.nationality.application.usecase.FindNationalityByIdUseCase;
import com.wheres.api.nationality.domain.entity.Nationality;
import com.wheres.api.person.domain.event.PersonSavedEvent;
import com.wheres.api.shared.exception.ElementAlreadyPresentException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertThrows;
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
        AccountRequestDTO dto = new AccountRequestDTO(
                true, "newuser", "password123", "New", "User",
                "123456", null, "MALE", 1L, "1234", "newbie"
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
    @DisplayName("Should throw ElementAlreadyPresentException when username already exists")
    void execute_shouldThrowException_whenUsernameExists() {
        // Given
        AccountRequestDTO dto = new AccountRequestDTO(
                true, "existinguser", "password123", "New", "User",
                "123456", null, "MALE", 1L, "1234", "newbie"
        );
        when(accountRepository.existsByUsername("existinguser")).thenReturn(true);

        // When & Then
        assertThrows(ElementAlreadyPresentException.class, () -> {
            createAccountUseCase.execute(dto);
        });

        verify(accountRepository, never()).save(any());
    }
}