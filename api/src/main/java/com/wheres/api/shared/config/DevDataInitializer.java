package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.model.Role;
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
        created += createIfNotExists("johndoe@email.com", "123456", "John", "Doe",
                "johndoe", LocalDate.of(1990, 5, 15), Gender.MALE, brazilNationality, englishLanguage,
                "Test user profile for development");

        created += createIfNotExists("janesmith@email.com", "123456", "Jane", "Smith",
                "janesmith", LocalDate.of(1992, 8, 22), Gender.FEMALE, brazilNationality, portugueseLanguage,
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

        // Greenwich Village folk/Beat Generation scene
        created += createIfNotExists("bobdylan@greenwich.com", "123456", "Bob", "Dylan", "bobdylan",
                LocalDate.of(1941, 5, 24), Gender.MALE, brazilNationality, englishLanguage,
                "Poet, singer-songwriter and Nobel laureate. Found his voice on the stages of Greenwich Village.");
        created += createIfNotExists("jackkerouac@greenwich.com", "123456", "Jack", "Kerouac", "jackkerouac",
                LocalDate.of(1922, 3, 12), Gender.MALE, brazilNationality, englishLanguage,
                "Beat Generation novelist. Author of On The Road. Always on the move.");
        created += createIfNotExists("allenginsberg@greenwich.com", "123456", "Allen", "Ginsberg", "allenginsberg",
                LocalDate.of(1926, 6, 3), Gender.MALE, brazilNationality, englishLanguage,
                "Poet and leading voice of the Beat Generation. 'I saw the best minds of my generation destroyed by madness.'");
        created += createIfNotExists("joanbaez@greenwich.com", "123456", "Joan", "Baez", "joanbaez",
                LocalDate.of(1941, 1, 9), Gender.FEMALE, brazilNationality, englishLanguage,
                "Folk singer, songwriter and activist. A three-octave voice and an unwavering moral compass.");
        created += createIfNotExists("davevanronk@greenwich.com", "123456", "Dave", "Van Ronk", "davevanronk",
                LocalDate.of(1936, 6, 30), Gender.MALE, brazilNationality, englishLanguage,
                "The Mayor of MacDougal Street. Mentor to a generation of folk musicians, including a young Bob Dylan.");
        // Uri Levine — investor / showcase account
        created += createIfNotExists("uri@levine.vc", "123456", "Uri", "Levine", "urilevine",
                LocalDate.of(1967, 6, 7), Gender.MALE, brazilNationality, englishLanguage,
                "Co-founder of Waze, entrepreneur and investor. 'Fall in Love with the Problem, Not the Solution.' Build it right, they will come.");

        // Spider-Man universe (MCU / Tom Holland era)
        created += createIfNotExists("peter@dailybugle.com", "123456", "Peter", "Parker", "peterparker",
                LocalDate.of(2001, 8, 10), Gender.MALE, brazilNationality, englishLanguage,
                "Friendly neighborhood Spider-Man. Queens, NY. Photographer at the Daily Bugle. Just your average guy with great responsibility.");
        created += createIfNotExists("mj@midtown.edu", "123456", "Michelle", "Jones-Watson", "mjwatson",
                LocalDate.of(2001, 12, 3), Gender.FEMALE, brazilNationality, englishLanguage,
                "Observant. Sarcastic. Not obsessed with anyone. Currently reading a very long book about the French Revolution.");
        created += createIfNotExists("ned@midtown.edu", "123456", "Ned", "Leeds", "nedleeds",
                LocalDate.of(2001, 3, 15), Gender.MALE, brazilNationality, englishLanguage,
                "Guy in the chair. LEGO Death Star builder. Best friend duties taken very seriously.");

        // Avengers
        created += createIfNotExists("tony@starkindustries.com", "123456", "Tony", "Stark", "tonystark",
                LocalDate.of(1970, 5, 29), Gender.MALE, brazilNationality, englishLanguage,
                "Genius, billionaire, playboy, philanthropist. I am Iron Man.");
        created += createIfNotExists("steve@avengers.org", "123456", "Steve", "Rogers", "steverogers",
                LocalDate.of(1918, 7, 4), Gender.MALE, brazilNationality, englishLanguage,
                "I can do this all day. Brooklyn born, forever an Avenger.");
        created += createIfNotExists("natasha@avengers.org", "123456", "Natasha", "Romanoff", "natasharomanoff",
                LocalDate.of(1984, 11, 22), Gender.FEMALE, brazilNationality, englishLanguage,
                "Former spy. Current Avenger. I have red in my ledger; I'd like to wipe it out.");

        // System bot account — owns all auto-imported data (Overture, Eventbrite, etc.)
        created += createIfNotExists("charlotte@wheres.app", "123456", "Charlotte", "Wheres", "charlotte",
                LocalDate.of(2000, 1, 1), Gender.FEMALE, brazilNationality, portugueseLanguage,
                "Official Wheres bot. I automatically discover and import places, events, and services for your neighborhood.");

        // Grant ROLE_ADMIN to johndoe and charlotte for dev dashboard access
        grantAdminIfNeeded("johndoe@email.com");
        grantAdminIfNeeded("charlotte@wheres.app");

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

        // Persist account + person first so JPA generates IDs and manages entities
        Account savedAccount = accountRepository.save(account);

        // After save, move seeded profile photo (if any) from alias -> generated person id
        try {
            java.util.UUID savedPersonId = savedAccount.getPerson().getId();
            java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("persons", aliasName, savedPersonId, "profile-photos");
            if (!photos.isEmpty()) {
                savedAccount.getPerson().setPhotoUrl(photos.get(0));
                // persist updated photoUrl
                savedAccount = accountRepository.save(savedAccount);
            }
        } catch (Exception e) {
            logger.warn("Failed to attach seeded profile photo for alias {}: {}", aliasName, e.getMessage());
        }

        // Don't publish PersonSavedEvent here - ElasticsearchDevInitializer will
        // handle bulk indexing after all test users are created, avoiding redundant ES operations

        return savedAccount;
    }

    private void grantAdminIfNeeded(String email) {
        accountRepository.findByUsername(email).ifPresent(account -> {
            if (!account.getRoles().contains(Role.ROLE_ADMIN)) {
                account.addRole(Role.ROLE_ADMIN);
                accountRepository.save(account);
                logger.info("Granted ROLE_ADMIN to {}", email);
            }
        });
    }
}
