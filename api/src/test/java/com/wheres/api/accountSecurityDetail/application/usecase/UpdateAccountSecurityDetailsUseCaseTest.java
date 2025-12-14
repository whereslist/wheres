package com.wheres.api.accountSecurityDetail.application.usecase;

import com.wheres.api.account.application.usecase.GetCurrentAccountUseCase;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.accountSecurityDetail.application.dto.UpdateAccountSecurityDetailsDTO;
import com.wheres.api.accountSecurityDetail.domain.entity.AccountSecurityDetail;
import com.wheres.api.nationality.application.usecase.FindNationalityByIdUseCase;
import com.wheres.api.nationality.domain.entity.Nationality;
import com.wheres.api.shared.enumerator.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateAccountSecurityDetailsUseCaseTest {

    @InjectMocks
    private UpdateAccountSecurityDetailsUseCase updateAccountSecurityDetailsUseCase;

    @Mock
    private GetCurrentAccountUseCase getCurrentAccountUseCase;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private FindNationalityByIdUseCase findNationalityByIdUseCase;

    @Mock
    private PasswordEncoder passwordEncoder;

    private Account mockAccount;
    private AccountSecurityDetail mockSecurityDetails;
    private Nationality initialNationality;
    private Nationality newNationality;

    @BeforeEach
    void setUp() {
        initialNationality = new Nationality();
        initialNationality.setId(UUID.randomUUID());

        mockSecurityDetails = new AccountSecurityDetail();
        mockSecurityDetails.setDateOfBirth(LocalDate.of(1990, 1, 1));
        mockSecurityDetails.setGender(Gender.MALE);
        mockSecurityDetails.setNationality(initialNationality);
        mockSecurityDetails.setPinCode("encoded_old_pin");

        mockAccount = new Account();
        mockAccount.setId(UUID.randomUUID());
        mockAccount.setAccountSecurityDetail(mockSecurityDetails);

        newNationality = new Nationality();
        newNationality.setId(UUID.randomUUID());

        // Common arrangement for all tests
        when(getCurrentAccountUseCase.execute()).thenReturn(mockAccount);
    }

    @Nested
    @DisplayName("Security Details Update Scenarios")
    class SecurityDetailsUpdate {

        @Test
        @DisplayName("Should update all details when all fields are provided")
        void execute_whenAllDetailsProvided_shouldUpdateAllFields() {
            // Arrange
            LocalDate newDateOfBirth = LocalDate.of(1995, 5, 5);
            String newGender = "F";
            UUID newNationalityId = UUID.randomUUID();
            String newPinCode = "5678";
            String newEncodedPin = "encoded_5678";

            var dto = new UpdateAccountSecurityDetailsDTO(newDateOfBirth, newGender, newNationalityId, newPinCode);

            when(findNationalityByIdUseCase.execute(newNationalityId)).thenReturn(newNationality);
            when(passwordEncoder.encode(newPinCode)).thenReturn(newEncodedPin);

            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);

            // Act
            updateAccountSecurityDetailsUseCase.execute(dto);

            // Assert
            verify(accountRepository).save(accountCaptor.capture());
            Account savedAccount = accountCaptor.getValue();
            AccountSecurityDetail updatedDetails = savedAccount.getAccountSecurityDetail();

            assertEquals(newDateOfBirth, updatedDetails.getDateOfBirth());
            assertEquals(Gender.FEMALE, updatedDetails.getGender());
            assertEquals(newNationality, updatedDetails.getNationality());
            assertEquals(newEncodedPin, updatedDetails.getPinCode());

            verify(findNationalityByIdUseCase).execute(newNationalityId);
            verify(passwordEncoder).encode(newPinCode);
        }

        @Test
        @DisplayName("Should update only date of birth when only it is provided")
        void execute_whenOnlyDateOfBirthProvided_shouldUpdateOnlyDateOfBirth() {
            // Arrange
            LocalDate newDateOfBirth = LocalDate.of(2000, 10, 10);
            var dto = new UpdateAccountSecurityDetailsDTO(newDateOfBirth, null, null, null);
            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);

            // Act
            updateAccountSecurityDetailsUseCase.execute(dto);

            // Assert
            verify(accountRepository).save(accountCaptor.capture());
            AccountSecurityDetail updatedDetails = accountCaptor.getValue().getAccountSecurityDetail();

            assertEquals(newDateOfBirth, updatedDetails.getDateOfBirth());
            assertEquals(Gender.MALE, updatedDetails.getGender()); // Should remain unchanged
            assertEquals(initialNationality, updatedDetails.getNationality()); // Should remain unchanged
            assertEquals("encoded_old_pin", updatedDetails.getPinCode()); // Should remain unchanged

            verify(findNationalityByIdUseCase, never()).execute(any(UUID.class));
            verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        @DisplayName("Should not update anything when DTO is empty")
        void execute_whenDtoIsEmpty_shouldNotChangeDetails() {
            // Arrange
            var dto = new UpdateAccountSecurityDetailsDTO(null, null, null, null);
            ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);

            // Act
            updateAccountSecurityDetailsUseCase.execute(dto);

            // Assert
            verify(accountRepository).save(accountCaptor.capture());
            AccountSecurityDetail updatedDetails = accountCaptor.getValue().getAccountSecurityDetail();

            assertEquals(LocalDate.of(1990, 1, 1), updatedDetails.getDateOfBirth());
            assertEquals(Gender.MALE, updatedDetails.getGender());
            assertEquals(initialNationality, updatedDetails.getNationality());
            assertEquals("encoded_old_pin", updatedDetails.getPinCode());

            verify(findNationalityByIdUseCase, never()).execute(any(UUID.class));
            verify(passwordEncoder, never()).encode(anyString());
        }
    }
}
