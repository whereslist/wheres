package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.domain.repository.AddressRepository;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.country.domain.repository.CountryRepository;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.region.domain.repository.RegionRepository;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.model.ServiceMode;
import com.wheres.api.service.domain.model.ServicePriceUnit;
import com.wheres.api.service.domain.model.ServiceStatus;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.serviceDocument.application.usecase.IndexServiceUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Component
@Profile("dev")
@Order(5)
public class DevServiceInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevServiceInitializer.class);

    private final ServiceRepository serviceRepository;
    private final AccountRepository accountRepository;
    private final PersonRepository personRepository;
    private final IndexServiceUseCase indexServiceUseCase;
    private final CountryRepository countryRepository;
    private final RegionRepository regionRepository;
    private final AddressRepository addressRepository;

    public DevServiceInitializer(ServiceRepository serviceRepository,
                                 AccountRepository accountRepository,
                                 PersonRepository personRepository,
                                 IndexServiceUseCase indexServiceUseCase,
                                 CountryRepository countryRepository,
                                 RegionRepository regionRepository,
                                 AddressRepository addressRepository) {
        this.serviceRepository = serviceRepository;
        this.accountRepository = accountRepository;
        this.personRepository = personRepository;
        this.indexServiceUseCase = indexServiceUseCase;
        this.countryRepository = countryRepository;
        this.regionRepository = regionRepository;
        this.addressRepository = addressRepository;
    }

    private static final NewAddressDTO CRYSTAL_COVE_CA = new NewAddressDTO(
            "USA", new BigDecimal("33.5950"), new BigDecimal("-117.8311"),
            "US-CA", null, null, "Crystal Cove", null, null, null,
            "Crystal Cove, CA, USA", null, null);

    private static final NewAddressDTO GREENWICH_VILLAGE_NY = new NewAddressDTO(
            "USA", new BigDecimal("40.7335"), new BigDecimal("-74.0027"),
            "US-NY", null, "Greenwich Village", "New York", null, null, null,
            "Greenwich Village, New York, NY, USA", null, null);

    private static final NewAddressDTO NEW_YORK_NY = new NewAddressDTO(
            "USA", new BigDecimal("40.7128"), new BigDecimal("-74.0060"),
            "US-NY", null, null, "New York", null, null, null,
            "New York, NY, USA", null, null);

    private static final NewAddressDTO SAO_PAULO_SP = new NewAddressDTO(
            "BRA", new BigDecimal("-23.5505"), new BigDecimal("-46.6333"),
            "BR-SP", null, null, "São Paulo", null, null, null,
            "São Paulo, SP, Brasil", null, null);

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Checking test services...");

        Account fredAccount    = accountRepository.findByUsername("fred@mysterymachine.com").orElse(null);
        Account velmaAccount   = accountRepository.findByUsername("velma@mysterymachine.com").orElse(null);
        Account dylanAccount   = accountRepository.findByUsername("bobdylan@greenwich.com").orElse(null);
        Account uriAccount     = accountRepository.findByUsername("uri@levine.vc").orElse(null);
        Account johndoeAccount = accountRepository.findByUsername("johndoe@email.com").orElse(null);

        int created = 0;

        // Fred — investigation consulting
        if (fredAccount != null) {
            created += create(fredAccount.getId(),
                    "investigation-consulting-fred01",
                    "Mystery Investigation Consulting",
                    "Private consulting for unexplained phenomena and mystery investigations. Online or in-person sessions.",
                    "Specializing in supernatural occurrences, haunted locations, and corporate fraud. 15+ years experience with the Mystery Machine team.",
                    new BigDecimal("150.00"), ServicePriceUnit.HOURLY, ServiceMode.BOTH,
                    CRYSTAL_COVE_CA, "(11) 98765-0001", null, true);
        }

        // Velma — research and tutoring
        if (velmaAccount != null) {
            created += create(velmaAccount.getId(),
                    "research-tutoring-velma01",
                    "Academic Research & Tutoring",
                    "Expert tutoring in science, history, and research methodology. Remote sessions available worldwide.",
                    "PhD-level knowledge in cryptozoology, ancient history, and forensic science. Customized study plans for all levels.",
                    new BigDecimal("90.00"), ServicePriceUnit.HOURLY, ServiceMode.REMOTE,
                    CRYSTAL_COVE_CA, null, "velma@mysterymachine.com", true);

            created += create(velmaAccount.getId(),
                    "data-analysis-velma02",
                    "Data Analysis & Reports",
                    "Professional data analysis, report writing, and evidence compilation for research projects.",
                    "Specialized in anomaly detection and pattern recognition. Deliverables include full written reports with citations.",
                    new BigDecimal("800.00"), ServicePriceUnit.TOTAL, ServiceMode.REMOTE,
                    CRYSTAL_COVE_CA, null, "velma@mysterymachine.com", true);
        }

        // Bob Dylan — music lessons
        if (dylanAccount != null) {
            created += create(dylanAccount.getId(),
                    "guitar-lessons-bd01",
                    "Acoustic Guitar Lessons",
                    "Learn folk, blues, and acoustic guitar techniques from an experienced musician. In-person or online.",
                    "Lessons tailored for beginners to advanced players. Covers fingerpicking, chord theory, songwriting basics. Flexible scheduling.",
                    new BigDecimal("120.00"), ServicePriceUnit.PER_SESSION, ServiceMode.BOTH,
                    GREENWICH_VILLAGE_NY, "(21) 98800-1111", null, true);

            created += create(dylanAccount.getId(),
                    "songwriting-coaching-bd02",
                    "Songwriting Coaching",
                    "One-on-one songwriting coaching — develop your voice, craft better lyrics, and structure compelling songs.",
                    "Monthly package includes 4 sessions + unlimited feedback via email. Portfolio review available.",
                    new BigDecimal("400.00"), ServicePriceUnit.MONTHLY, ServiceMode.REMOTE,
                    GREENWICH_VILLAGE_NY, "(21) 98800-1111", null, true);
        }

        // Uri — startup mentoring
        if (uriAccount != null) {
            created += create(uriAccount.getId(),
                    "startup-mentoring-uri01",
                    "Startup Mentoring Session",
                    "One-on-one mentoring for early-stage startup founders. Problem validation, growth strategy, and investor pitch review.",
                    "Author of 'Fall in Love with the Problem'. Founder of Waze. Session includes pre-call questionnaire and follow-up notes.",
                    new BigDecimal("500.00"), ServicePriceUnit.PER_SESSION, ServiceMode.REMOTE,
                    NEW_YORK_NY, null, "uri@levine.vc", true);
        }

        // John Doe — home services
        if (johndoeAccount != null) {
            created += create(johndoeAccount.getId(),
                    "home-renovation-jd01",
                    "Home Renovation & Carpentry",
                    "General carpentry, furniture assembly, and small home renovations in São Paulo.",
                    "10+ years experience with residential projects. Budget estimate provided before work begins. Available weekdays and Saturdays.",
                    new BigDecimal("250.00"), ServicePriceUnit.DAILY, ServiceMode.ON_SITE,
                    SAO_PAULO_SP, "(11) 99000-0001", null, true);
        }

        if (created > 0) {
            logger.info("Created {} new test service(s)", created);
        } else {
            logger.info("All test services already exist");
        }
    }

    private int create(UUID ownerAccountId,
                       String slug, String title, String description,
                       String additionalInfo,
                       BigDecimal price, ServicePriceUnit priceUnit, ServiceMode mode,
                       NewAddressDTO addressDTO, String contactPhone, String contactEmail,
                       boolean showProvider) {
        var existing = serviceRepository.findBySlug(slug);
        if (existing.isPresent()) {
            indexServiceUseCase.execute(existing.get());
            return 0;
        }

        var personOpt = personRepository.findByAccountId(ownerAccountId);
        if (personOpt.isEmpty()) return 0;
        Alias ownerAlias = personOpt.get().getAlias();
        String ownerAliasName = personOpt.get().getAliasName();

        Address address = createAddress(addressDTO);

        Service service = new Service(
                null,
                slug,
                ownerAccountId,
                ownerAlias,
                title,
                description,
                additionalInfo,
                price,
                "BRL",
                priceUnit,
                ServiceStatus.ACTIVE,
                mode,
                null,
                address,
                contactPhone,
                contactEmail,
                showProvider,
                true,
                null,
                null,
                null,
                null,
                null,
                false
        );

        Service saved = serviceRepository.save(service);
        java.util.List<String> photoUrls = DevSeedFileHelper.moveAliasFilesToId("services", slug, saved.getId(), "photos");
        if (!photoUrls.isEmpty()) {
            saved.setPhotoUrls(photoUrls);
            serviceRepository.save(saved);
        }
        indexServiceUseCase.execute(saved);
        logger.info("Created test service: '{}' (@{}) with {} photo(s)", title, ownerAliasName, photoUrls.size());
        return 1;
    }

    private Address createAddress(NewAddressDTO dto) {
        try {
            var country = countryRepository.findByCountryCode(dto.countryCode()).orElse(null);
            if (country == null) return null;
            var region = dto.regionCode() != null
                    ? regionRepository.findByRegionCodeAndCountry(dto.regionCode(), country).orElse(null)
                    : null;
            return addressRepository.save(Address.builder()
                    .country(country).region(region)
                    .latitude(dto.latitude()).longitude(dto.longitude())
                    .formattedAddress(dto.formattedAddress())
                    .build());
        } catch (Exception e) {
            logger.warn("Could not create address: {}", e.getMessage());
            return null;
        }
    }
}
