package com.wheres.api.account.application.usecase;

import com.wheres.api.account.application.dto.NewAccountDTO;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.model.Role;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.accountSecurityDetail.domain.entity.AccountSecurityDetail;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.alias.application.usecase.CheckAliasAvailabilityUseCase; // Added missing import
import com.wheres.api.alias.domain.service.AliasGenerator; // Added missing import
import com.wheres.api.language.application.usecase.FindLanguageByLanguageCodeUseCase;
import com.wheres.api.nationality.application.usecase.FindNationalityByIdUseCase;
import com.wheres.api.nationality.domain.entity.Nationality;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.event.PersonSavedEvent;
import com.wheres.api.sender.domain.gateway.EmailSenderGateway; // Added missing import
import com.wheres.api.sender.domain.model.EmailMessage; // Added missing import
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
import java.util.UUID;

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

    @Mock
    private AliasGenerator aliasGenerator; // Added mock for AliasGenerator

    @Mock
    private CheckAliasAvailabilityUseCase checkAliasAvailabilityUseCase; // Added mock

    @Mock
    private EmailSenderGateway emailSenderGateway; // Added mock

    private NewAccountDTO newAccountDTO;
    private Nationality mockNationality;

    // Using @BeforeEach to set up common test data, reducing code duplication.
    @BeforeEach
    void setUp() {
        newAccountDTO = new NewAccountDTO(
                true,
                "newuser123@email.com",
                "Password123!",
                "John",
                LocalDate.of(1990, 5, 15),
                "M",
                UUID.randomUUID()
        );

        mockNationality = new Nationality(); // Assuming a simple constructor
        mockNationality.setId(UUID.randomUUID());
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
            when(findNationalityByIdUseCase.execute(newAccountDTO.nationalityId())).thenReturn(mockNationality);
            // Mock AliasGenerator behavior
            when(aliasGenerator.generateFromName(anyString(), anyString())).thenReturn("john.doe");
            // Mock CheckAliasAvailabilityUseCase behavior for the do-while loop
            when(checkAliasAvailabilityUseCase.execute(anyString())).thenReturn(true);

            // Mock AccountRepository.save to return the passed Account object
            // This ensures that 'createdAccount' in the UseCase is not null
            when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
                Account account = invocation.getArgument(0);
                // Set an ID as it would be set by the repository
                account.setId(UUID.randomUUID());
                // Ensure the associated Person also has an ID
                if (account.getPerson() != null) {
                    account.getPerson().setId(UUID.randomUUID());
                }
                return account;
            });


            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
            ArgumentCaptor<PersonSavedEvent> eventCaptor = ArgumentCaptor.forClass(PersonSavedEvent.class);

            // Mock emailSenderGateway.send to do nothing as it's a void method
            doNothing().when(emailSenderGateway).send(any(EmailMessage.class));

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
            assertEquals(savedAccount, securityDetail.getAccount(), "Back-reference from SecurityDetail to Account should be set.");

            // 7. Assert event payload
            var personId = eventCaptor.getValue().personId();
            assertNotNull(personId);
            assertEquals(associatedPerson.getId(), personId);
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