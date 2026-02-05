package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.accountPreference.domain.entity.AccountPreference;
import com.wheres.api.accountSecurityDetail.domain.entity.AccountSecurityDetail;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.language.domain.entity.Language;
import com.wheres.api.language.domain.repository.LanguageRepository;
import com.wheres.api.nationality.domain.entity.Nationality;
import com.wheres.api.nationality.domain.repository.NationalityRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.shared.enumerator.Gender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Component
@Profile("dev")
@Order(1)
public class DevDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevDataInitializer.class);

    private static final UUID BRAZIL_NATIONALITY_ID = UUID.fromString("f07044bc-526b-4f6d-bbdc-da025f792251");

    private final AccountRepository accountRepository;
    private final LanguageRepository languageRepository;
    private final NationalityRepository nationalityRepository;
    private final PasswordEncoder passwordEncoder;

    public DevDataInitializer(
            AccountRepository accountRepository,
            LanguageRepository languageRepository,
            NationalityRepository nationalityRepository,
            PasswordEncoder passwordEncoder) {
        this.accountRepository = accountRepository;
        this.languageRepository = languageRepository;
        this.nationalityRepository = nationalityRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Checking test users...");

        Language englishLanguage = languageRepository.findLanguageByLanguageCode("en-US")
                .orElseThrow(() -> new RuntimeException("Language en-US not found"));
        Language portugueseLanguage = languageRepository.findLanguageByLanguageCode("pt-BR")
                .orElseThrow(() -> new RuntimeException("Language pt-BR not found"));
        Nationality brazilNationality = nationalityRepository.findById(BRAZIL_NATIONALITY_ID)
                .orElseThrow(() -> new RuntimeException("Nationality not found"));

        int created = 0;

        // Original test users
        created += createIfNotExists("johndoe@email.com", "123456", "John", "Doe", "johndoe",
                LocalDate.of(1990, 5, 15), Gender.MALE, brazilNationality, englishLanguage,
                "Test user profile for development");

        created += createIfNotExists("janesmith@email.com", "123456", "Jane", "Smith", "janesmith",
                LocalDate.of(1992, 8, 22), Gender.FEMALE, brazilNationality, portugueseLanguage,
                "Test user profile for development");

        // Scooby-Doo Gang
        created += createIfNotExists("fred@mysterymachine.com", "123456", "Fred", "Jones", "fred",
                LocalDate.of(1990, 2, 14), Gender.MALE, brazilNationality, englishLanguage,
                "Leader of Mystery Inc. I love setting traps!");

        created += createIfNotExists("daphne@mysterymachine.com", "123456", "Daphne", "Blake", "daphne",
                LocalDate.of(1991, 7, 21), Gender.FEMALE, brazilNationality, englishLanguage,
                "Fashion-forward mystery solver. Danger-prone but determined!");

        created += createIfNotExists("velma@mysterymachine.com", "123456", "Velma", "Dinkley", "velma",
                LocalDate.of(1991, 10, 5), Gender.FEMALE, brazilNationality, englishLanguage,
                "Jinkies! The brains of Mystery Inc. Lost my glasses again...");

        created += createIfNotExists("shaggy@mysterymachine.com", "123456", "Norville", "Rogers", "shaggy",
                LocalDate.of(1990, 9, 13), Gender.MALE, brazilNationality, englishLanguage,
                "Like, zoinks! Best friends with Scooby. Always hungry!");

        created += createIfNotExists("scooby@mysterymachine.com", "123456", "Scooby", "Doo", "scoobydoo",
                LocalDate.of(1969, 9, 13), Gender.MALE, brazilNationality, portugueseLanguage,
                "Scooby-Dooby-Doo! Ruh-roh!");

        if (created > 0) {
            logger.info("Created {} new test user(s)", created);
        } else {
            logger.info("All test users already exist");
        }
    }

    private int createIfNotExists(String email, String password, String firstName, String lastName,
            String aliasName, LocalDate dateOfBirth, Gender gender, Nationality nationality,
            Language language, String description) {
        if (accountRepository.existsByUsername(email)) {
            return 0;
        }
        Account account = createTestUser(email, password, firstName, lastName, aliasName,
                dateOfBirth, gender, nationality, language, description);
        logger.info("Created test user: {} with alias @{}", account.getUsername(), account.getPerson().getAliasName());
        return 1;
    }

    private Account createTestUser(
            String email,
            String password,
            String firstName,
            String lastName,
            String aliasName,
            LocalDate dateOfBirth,
            Gender gender,
            Nationality nationality,
            Language language,
            String description) {

        String encodedPassword = passwordEncoder.encode(password);

        Account account = new Account(email, encodedPassword, firstName);
        account.setLastName(lastName);

        Alias alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.PERSON)
                .build();

        Person person = new Person();
        person.setName(firstName + " " + lastName);
        person.setAlias(alias);
        person.setDescription(description);
        person.setCreatedAt(LocalDate.now());
        person.setExpiresAt(LocalDate.now().plusYears(6));

        account.setPerson(person);

        AccountSecurityDetail securityDetail = new AccountSecurityDetail();
        securityDetail.setDateOfBirth(dateOfBirth);
        securityDetail.setGender(gender);
        securityDetail.setNationality(nationality);

        account.setAccountSecurityDetail(securityDetail);

        AccountPreference accountPreference = new AccountPreference();
        accountPreference.setLanguage(language);

        account.setAccountPreference(accountPreference);

        Account savedAccount = accountRepository.save(account);

        // Don't publish PersonSavedEvent here - ElasticsearchDevInitializer will handle bulk indexing
        // after all test users are created, avoiding redundant ES operations

        return savedAccount;
    }
}
