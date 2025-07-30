package com.wheres.api.person.infrastructure.persistence;

import com.wheres.api.account.infrastructure.persistence.AccountEntity;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import com.wheres.api.language.infrastructure.persistence.LanguageEntity;
import com.wheres.api.nationality.infrastructure.persistence.NationalityEntity;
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

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test suite for {@link SpringDataPersonRepository}.
 * Uses the established robust setup to test custom queries.
 */
@ActiveProfiles("test")
@DataJpaTest
class SpringDataPersonRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SpringDataPersonRepository personRepository;

    private AccountEntity savedAccount;
    private final String VALID_ALIAS = "testalias1";

    @BeforeEach
    void setUp() {
        // Reusing the complete, valid setup from the previous test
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
        language.setLanguageCode("pt-BR");
        language.setLanguageName("Português");
        entityManager.persist(language);

        AliasEntity alias = new AliasEntity();
        alias.setAliasName(VALID_ALIAS);
        alias.setAliasType(AliasType.PERSON);
        entityManager.persist(alias);

        AccountEntity accountEntity = new AccountEntity();
        accountEntity.setUsername("testuser1");
        accountEntity.setPassword("ValidPassword123");
        accountEntity.setFirstName("Test");
        // ... set other account fields ...

        PersonEntity person = new PersonEntity();
        person.getProfile().setName("Test Person");
        person.setAccountEntity(accountEntity);
        person.setCreatedAt(LocalDate.now());
        person.setExpiresAt(LocalDate.now().plusYears(1));
        person.setAliasEntity(alias);
        accountEntity.setPersonEntity(person);

        // Persist the account, which cascades to the person
        savedAccount = entityManager.persistAndFlush(accountEntity);
    }

    @Test
    @DisplayName("findByAliasName should return person when alias exists")
    void findByAliasName_whenAliasExists_shouldReturnPerson() {
        // Act
        Optional<PersonEntity> foundPerson = personRepository.findByAliasName(VALID_ALIAS);

        // Assert
        assertThat(foundPerson).isPresent();
        assertThat(foundPerson.get().getAliasEntity().getAliasName()).isEqualTo(VALID_ALIAS);
        assertThat(foundPerson.get().getProfile().getName()).isEqualTo("Test Person");
    }

    @Test
    @DisplayName("findByAliasName should return empty when alias does not exist")
    void findByAliasName_whenAliasDoesNotExist_shouldReturnEmpty() {
        // Act
        Optional<PersonEntity> foundPerson = personRepository.findByAliasName("non_existent_alias");

        // Assert
        assertThat(foundPerson).isNotPresent();
    }

    @Test
    @DisplayName("findByAccountId should return person when account ID exists")
    void findByAccountId_whenAccountExists_shouldReturnPerson() {
        // Act
        Optional<PersonEntity> foundPerson = personRepository.findByAccountId(savedAccount.getId());

        // Assert
        assertThat(foundPerson).isPresent();
        assertThat(foundPerson.get().getAccountEntity().getId()).isEqualTo(savedAccount.getId());
    }

    @Test
    @DisplayName("findByAccountId should return empty when account ID does not exist")
    void findByAccountId_whenAccountDoesNotExist_shouldReturnEmpty() {
        // Act
        Optional<PersonEntity> foundPerson = personRepository.findByAccountId(999L); // A non-existent ID

        // Assert
        assertThat(foundPerson).isNotPresent();
    }
}
