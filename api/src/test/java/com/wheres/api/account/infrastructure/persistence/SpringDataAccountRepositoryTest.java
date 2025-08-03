package com.wheres.api.account.infrastructure.persistence;

import com.wheres.api.account.domain.model.Role;
import com.wheres.api.accountPreference.infrastructure.persistence.AccountPreferenceEntity;
import com.wheres.api.accountSecurityDetail.infrastructure.persistence.AccountSecurityDetailEntity;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import com.wheres.api.language.infrastructure.persistence.LanguageEntity;
import com.wheres.api.nationality.infrastructure.persistence.NationalityEntity;
import com.wheres.api.person.infrastructure.persistence.PersonEntity;
import com.wheres.api.shared.enumerator.Gender;
import com.wheres.api.text.infrastructure.persistence.TextEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test suite for {@link SpringDataAccountRepository}.
 * Uses @DataJpaTest to test the JPA persistence layer in isolation.
 *
 * @ActiveProfiles("test") ensures that test-specific properties are used,
 * providing a clean, in-memory database for each test run without initial data.
 */
@ActiveProfiles("test")
@DataJpaTest
class SpringDataAccountRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SpringDataAccountRepository accountRepository;

    private final String VALID_USERNAME = "testuser1";

    @BeforeEach
    void setUp() {

        TextEntity countryText = new TextEntity();
        countryText.setDefaultText("Brazil");
        entityManager.persist(countryText);

        TextEntity nationalityText = new TextEntity();
        nationalityText.setDefaultText("Brazilian");
        entityManager.persist(nationalityText);

        CountryEntity country = new CountryEntity();
        country.setCountryCodeAlpha2("BR");
        country.setCountryCodeAlpha3("BRA");
        country.setTextEntity(countryText);
        entityManager.persist(country);

        NationalityEntity nationality = new NationalityEntity();
        nationality.setCountryEntity(country);
        nationality.setTextEntity(nationalityText);
        entityManager.persist(nationality);

        LanguageEntity language = new LanguageEntity();
        language.setLanguageCode("pt-BR"); // Este é o @Id
        language.setLanguageName("Português");
        entityManager.persist(language);

        AliasEntity alias = new AliasEntity();
        alias.setAliasName("testalias1");
        alias.setAliasType(AliasType.PERSON);
        entityManager.persist(alias);

        AccountEntity accountEntity = new AccountEntity();
        accountEntity.setUsername(VALID_USERNAME);
        accountEntity.setPassword("ValidPassword123");
        accountEntity.setFirstName("Test");
        accountEntity.setLastName("User");
        accountEntity.setRoles(Set.of(Role.ROLE_USER));
        accountEntity.setEnabled(true);
        accountEntity.setAccountNonLocked(true);
        accountEntity.setAccountNonExpired(true);
        accountEntity.setCredentialsNonExpired(true);

        AccountSecurityDetailEntity securityDetail = new AccountSecurityDetailEntity();
        securityDetail.setAccountEntity(accountEntity);
        securityDetail.setDateOfBirth(LocalDate.of(1990, 1, 1));
        securityDetail.setGender(Gender.MALE);
        securityDetail.setPinCode("1234");
        securityDetail.setNationalityEntity(nationality);

        AccountPreferenceEntity preference = new AccountPreferenceEntity();
        preference.setAccountEntity(accountEntity);
        preference.setLanguageEntity(language);

        PersonEntity person = new PersonEntity();
        person.getProfile().setName("Test Person");
        person.setAccountEntity(accountEntity);
        person.setCreatedAt(LocalDate.now());
        person.setExpiresAt(LocalDate.now().plusYears(1));
        person.setAliasEntity(alias);

        accountEntity.setAccountSecurityDetailEntity(securityDetail);
        accountEntity.setAccountPreferenceEntity(preference);
        accountEntity.setPersonEntity(person);

        entityManager.persistAndFlush(accountEntity);
    }

    @Test
    @DisplayName("findByUsername should return account entity when user exists")
    void findByUsername_whenUserExists_shouldReturnAccountEntity() {
        Optional<AccountEntity> foundAccount = accountRepository.findByUsername(VALID_USERNAME);
        assertThat(foundAccount).isPresent();
        assertThat(foundAccount.get().getUsername()).isEqualTo(VALID_USERNAME);
    }

    @Test
    @DisplayName("findByUsername should return empty optional when user does not exist")
    void findByUsername_whenUserDoesNotExist_shouldReturnEmpty() {
        Optional<AccountEntity> foundAccount = accountRepository.findByUsername("nonexistentuser");
        assertThat(foundAccount).isNotPresent();
    }

    @Test
    @DisplayName("existsByUsername should return true when user exists")
    void existsByUsername_whenUserExists_shouldReturnTrue() {
        boolean exists = accountRepository.existsByUsername(VALID_USERNAME);
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("existsByUsername should return false when user does not exist")
    void existsByUsername_whenUserDoesNotExist_shouldReturnFalse() {
        boolean exists = accountRepository.existsByUsername("nonexistentuser");
        assertThat(exists).isFalse();
    }
}
