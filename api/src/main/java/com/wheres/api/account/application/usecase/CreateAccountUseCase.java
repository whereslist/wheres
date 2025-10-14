package com.wheres.api.account.application.usecase;

import com.wheres.api.account.application.dto.NewAccountDTO;
import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.accountPreference.domain.entity.AccountPreference;
import com.wheres.api.accountSecurityDetail.domain.entity.AccountSecurityDetail;
import com.wheres.api.alias.application.usecase.CheckAliasAvailabilityUseCase;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.alias.domain.service.AliasGenerator;
import com.wheres.api.language.application.usecase.FindLanguageByLanguageCodeUseCase;
import com.wheres.api.language.domain.entity.Language;
import com.wheres.api.nationality.application.usecase.FindNationalityByIdUseCase;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.event.PersonSavedEvent;
import com.wheres.api.sender.domain.gateway.EmailSenderGateway;
import com.wheres.api.sender.domain.model.EmailMessage;
import com.wheres.api.shared.enumerator.Gender;
import com.wheres.api.shared.exception.ElementAlreadyPresentException;
import com.wheres.api.shared.exception.ElementNotFoundException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Locale;

@Service
public class CreateAccountUseCase {

    private static final Logger log = LoggerFactory.getLogger(CreateAccountUseCase.class);

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final FindNationalityByIdUseCase findNationalityByIdUseCase;
    private final FindLanguageByLanguageCodeUseCase findLanguageByLanguageCodeUseCase;
    private final CheckAliasAvailabilityUseCase checkAliasAvailabilityUseCase;
    private final ApplicationEventPublisher eventPublisher;
    private final AliasGenerator aliasGenerator;
    private final EmailSenderGateway emailSender;

    @Value("${wheres.email.from}")
    private String fromEmail;

    @Value("${wheres.email.from-name}")
    private String fromName;

    public CreateAccountUseCase(
            AccountRepository accountRepository,
            PasswordEncoder passwordEncoder,
            FindNationalityByIdUseCase findNationalityByIdUseCase,
            FindLanguageByLanguageCodeUseCase findLanguageByLanguageCodeUseCase,
            CheckAliasAvailabilityUseCase checkAliasAvailabilityUseCase,
            ApplicationEventPublisher eventPublisher,
            AliasGenerator aliasGenerator,
            EmailSenderGateway emailSender) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.findNationalityByIdUseCase = findNationalityByIdUseCase;
        this.findLanguageByLanguageCodeUseCase = findLanguageByLanguageCodeUseCase;
        this.checkAliasAvailabilityUseCase = checkAliasAvailabilityUseCase;
        this.eventPublisher = eventPublisher;
        this.aliasGenerator = aliasGenerator;
        this.emailSender = emailSender;
    }

    @Transactional
    public void execute(NewAccountDTO dto) {
        if (accountRepository.existsByUsername(dto.username())) {
            throw new ElementAlreadyPresentException(dto.username());
        }

        String encodedPassword = passwordEncoder.encode(dto.password());
        var newAccount = new Account(dto.username(), encodedPassword, dto.firstName());

        String aliasName;
        do {
            aliasName = aliasGenerator.generateFromName(dto.firstName(), "user");
        } while (!checkAliasAvailabilityUseCase.execute(aliasName));

        var alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.PERSON)
                .build();

        var person = new Person();
        person.setName(newAccount.getFirstName());
        person.setAlias(alias);
        person.setCreatedAt(LocalDate.now());
        person.setExpiresAt(LocalDate.now().plusYears(6));

        newAccount.setPerson(person);

        var nationality = findNationalityByIdUseCase.execute(dto.nationalityId());

        AccountSecurityDetail securityDetail = new AccountSecurityDetail();
        securityDetail.setDateOfBirth(dto.dateOfBirth());
        securityDetail.setGender(Gender.convertValue(dto.gender()));
        securityDetail.setNationality(nationality);

        String encodedPinCode = passwordEncoder.encode(dto.pinCode());

        securityDetail.setPinCode(encodedPinCode);

        newAccount.setAccountSecurityDetail(securityDetail);

        Locale currentUserLocale = LocaleContextHolder.getLocale();
        Language userLanguage;

        try {
            userLanguage = findLanguageByLanguageCodeUseCase.execute(currentUserLocale.toLanguageTag());
        } catch (ElementNotFoundException e) {
            log.warn("Language '{}' not found for new account '{}'. Using default language 'en-US'.", currentUserLocale.toLanguageTag(), dto.username());
            userLanguage = findLanguageByLanguageCodeUseCase.execute("en-US");
        }

        var accountPreference = new AccountPreference();
        accountPreference.setLanguage(userLanguage);

        newAccount.setAccountPreference(accountPreference);

        var createdAccount = accountRepository.save(newAccount);

        String subject = "Bem-vindo ao Wheres!";
        String body = String.format("<h1>Olá, %s!</h1><p>Seu cadastro foi realizado com sucesso.</p>", createdAccount.getFirstName());

        EmailMessage message = EmailMessage.builder()
                .to(createdAccount.getUsername())
                .toName(createdAccount.getFirstName())
                .from(fromEmail)
                .fromName(fromName)
                .subject(subject)
                .body(body)
                .build();
        emailSender.send(message);
        eventPublisher.publishEvent(new PersonSavedEvent(person));
    }
}
