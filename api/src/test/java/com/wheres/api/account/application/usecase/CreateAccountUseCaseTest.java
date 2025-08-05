package com.wheres.api.account.application.usecase;

import com.wheres.api.account.application.dto.NewAccountDTO;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.model.Role;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.accountSecurityDetail.domain.entity.AccountSecurityDetail;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.language.application.usecase.FindLanguageByLanguageCodeUseCase;
import com.wheres.api.nationality.application.usecase.FindNationalityByIdUseCase;
import com.wheres.api.nationality.domain.entity.Nationality;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.event.PersonSavedEvent;
import com.wheres.api.shared.enumerator.Gender;
import com.wheres.api.shared.exception.ElementAlreadyPresentException;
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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Test suite for {@link CreateAccountUseCase}.
 * This class follows a senior-level approach, using nested classes for context,
 * a @BeforeEach setup for reusable test data, and detailed assertions to ensure
 * behavior correctness and data integrity.
 */
@ExtendWith(MockitoExtension.class)
class CreateAccountUseCaseTest {

    @InjectMocks
    private CreateAccountUseCase createAccountUseCase;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private FindNationalityByIdUseCase findNationalityByIdUseCase;

    @Mock
    private FindLanguageByLanguageCodeUseCase findLanguageByLanguageCodeUseCase;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private NewAccountDTO newAccountDTO;
    private Nationality mockNationality;

    // Using @BeforeEach to set up common test data, reducing code duplication.
    @BeforeEach
    void setUp() {
        newAccountDTO = new NewAccountDTO(
                true,
                "newuser123",
                "Password123!",
                "John",
                LocalDate.of(1990, 5, 15),
                "M",
                1L,
                "1234",
                "johndoe_alias"
        );

        mockNationality = new Nationality(); // Assuming a simple constructor
        mockNationality.setId(1L);
    }

    @Nested
    @DisplayName("Happy Path Scenarios")
    class HappyPath {

        @Test
        @DisplayName("Should create account, person, and security details successfully")
        void execute_whenUsernameIsUnique_shouldCreateAndSaveAllEntities() {
            // Arrange
            when(accountRepository.existsByUsername(newAccountDTO.username())).thenReturn(false);
            when(passwordEncoder.encode(newAccountDTO.password())).thenReturn("encodedPassword");
            when(passwordEncoder.encode(newAccountDTO.pinCode())).thenReturn("encodedPinCode");
            when(findNationalityByIdUseCase.execute(newAccountDTO.nationalityId())).thenReturn(mockNationality);

            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
            ArgumentCaptor<PersonSavedEvent> eventCaptor = ArgumentCaptor.forClass(PersonSavedEvent.class);

            // Act
            createAccountUseCase.execute(newAccountDTO);

            // Assert
            // 1. Verify that the save method was called exactly once.
            verify(accountRepository).save(accountCaptor.capture());
            Account savedAccount = accountCaptor.getValue();

            // 2. Verify interactions with dependencies
            verify(passwordEncoder).encode(newAccountDTO.password());
            verify(findNationalityByIdUseCase).execute(newAccountDTO.nationalityId());
            verify(eventPublisher).publishEvent(eventCaptor.capture());

            // 3. Assert properties of the created Account
            assertNotNull(savedAccount);
            assertEquals(newAccountDTO.username(), savedAccount.getUsername());
            assertEquals("encodedPassword", savedAccount.getPassword());
            assertEquals(newAccountDTO.firstName(), savedAccount.getFirstName());

            // 4. Assert default values set by the Account constructor
            assertTrue(savedAccount.isEnabled());
            assertTrue(savedAccount.isAccountNonExpired());
            assertTrue(savedAccount.isAccountNonLocked());
            assertTrue(savedAccount.isCredentialsNonExpired());
            assertTrue(savedAccount.getRoles().contains(Role.ROLE_USER));
            assertEquals(1, savedAccount.getRoles().size());

            // 5. Assert properties of the associated Person
            Person associatedPerson = savedAccount.getPerson();
            assertNotNull(associatedPerson);
            assertEquals(newAccountDTO.firstName(), associatedPerson.getName());
            assertNotNull(associatedPerson.getAlias());
            assertEquals(newAccountDTO.personAliasName(), associatedPerson.getAlias().getAliasName());
            assertEquals(AliasType.PERSON, associatedPerson.getAlias().getAliasType());
            assertEquals(LocalDate.now(), associatedPerson.getCreatedAt());
            assertEquals(LocalDate.now().plusYears(6), associatedPerson.getExpiresAt());
            assertEquals(savedAccount, associatedPerson.getAccount(), "Back-reference from Person to Account should be set.");

            // 6. Assert properties of the associated AccountSecurityDetail
            AccountSecurityDetail securityDetail = savedAccount.getAccountSecurityDetail();
            assertNotNull(securityDetail);
            assertEquals(newAccountDTO.dateOfBirth(), securityDetail.getDateOfBirth());
            assertEquals(Gender.MALE, securityDetail.getGender());
            assertEquals(mockNationality, securityDetail.getNationality());
            assertEquals("encodedPinCode", securityDetail.getPinCode());
            assertEquals(savedAccount, securityDetail.getAccount(), "Back-reference from SecurityDetail to Account should be set.");

            // 7. Assert event payload
            Person savedPersonInEvent = eventCaptor.getValue().person();
            assertNotNull(savedPersonInEvent);
            assertEquals(associatedPerson, savedPersonInEvent);
        }
    }

    @Nested
    @DisplayName("Unhappy Path and Edge Case Scenarios")
    class UnhappyPath {

        @Test
        @DisplayName("Should throw ElementAlreadyPresentException if username already exists")
        void execute_whenUsernameExists_shouldThrowException() {
            // Arrange
            when(accountRepository.existsByUsername(newAccountDTO.username())).thenReturn(true);

            // Act & Assert
            assertThrows(ElementAlreadyPresentException.class, () -> {
                createAccountUseCase.execute(newAccountDTO);
            }, "Should throw ElementAlreadyPresentException for duplicate username.");

            // Verify that no interactions happened with services that are called after the check
            verify(passwordEncoder, never()).encode(anyString());
            verify(accountRepository, never()).save(any(Account.class));
            verify(eventPublisher, never()).publishEvent(any());
        }
    }
}