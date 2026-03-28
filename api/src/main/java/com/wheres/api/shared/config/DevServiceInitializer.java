package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.region.infrastructure.persistence.RegionEntity;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.model.ServiceMode;
import com.wheres.api.service.domain.model.ServicePriceUnit;
import com.wheres.api.service.domain.model.ServiceStatus;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.serviceDocument.application.usecase.IndexServiceUseCase;
import com.wheres.api.shared.feature.domain.entity.AvailabilityRule;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.wheres.api.shared.feature.domain.entity.ContactInfo;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@Profile("dev")
@Order(5)
public class DevServiceInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevServiceInitializer.class);

    @PersistenceContext
    private EntityManager em;

    private final ServiceRepository serviceRepository;
    private final AccountRepository accountRepository;
    private final PersonRepository personRepository;
    private final IndexServiceUseCase indexServiceUseCase;

    public DevServiceInitializer(ServiceRepository serviceRepository,
                                 AccountRepository accountRepository,
                                 PersonRepository personRepository,
                                 IndexServiceUseCase indexServiceUseCase) {
        this.serviceRepository = serviceRepository;
        this.accountRepository = accountRepository;
        this.personRepository = personRepository;
        this.indexServiceUseCase = indexServiceUseCase;
    }

    // country / region codes
    private static final String USA = "USA";
    private static final String BRA = "BRA";
    private static final String US_CA = "US-CA";
    private static final String US_NY = "US-NY";
    private static final String BR_SP = "BR-SP";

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

        // Availability rule helpers
        List<AvailabilityRule> WEEKDAYS_PM_EVE = weekdayRules(LocalTime.of(13, 0), LocalTime.of(21, 0));
        List<AvailabilityRule> WEEKDAYS_AM_PM  = weekdayRules(LocalTime.of(8, 0), LocalTime.of(18, 0));
        List<AvailabilityRule> WEEKDAYS_ALL    = weekdayRules(LocalTime.of(8, 0), LocalTime.of(21, 0));
        List<AvailabilityRule> MON_SAT_AM_PM   = rules(
                List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY),
                LocalTime.of(8, 0), LocalTime.of(18, 0));
        List<AvailabilityRule> FRI_SAT_SUN_PM_EVE = rules(
                List.of(DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY),
                LocalTime.of(14, 0), LocalTime.of(22, 0));
        List<AvailabilityRule> ALL_DAYS_AM_PM = rules(
                List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY),
                LocalTime.of(8, 0), LocalTime.of(18, 0));

        // Fred — investigation consulting (weekdays, afternoons+evenings)
        if (fredAccount != null) {
            created += create(fredAccount.getId(),
                    "investigation-consulting-fred01",
                    "Mystery Investigation Consulting",
                    "Private consulting for unexplained phenomena and mystery investigations. Online or in-person sessions.",
                    "Specializing in supernatural occurrences, haunted locations, and corporate fraud. 15+ years experience with the Mystery Machine team.",
                    new BigDecimal("150.00"), ServicePriceUnit.HOURLY, ServiceMode.BOTH,
                    USA, US_CA, new BigDecimal("33.5950"), new BigDecimal("-117.8311"), "Crystal Cove, CA, USA",
                    "(949) 555-0101", null, true,
                    WEEKDAYS_PM_EVE);
        }

        // Velma — research and tutoring (weekdays, mornings+afternoons)
        if (velmaAccount != null) {
            created += create(velmaAccount.getId(),
                    "research-tutoring-velma01",
                    "Academic Research & Tutoring",
                    "Expert tutoring in science, history, and research methodology. Remote sessions available worldwide.",
                    "PhD-level knowledge in cryptozoology, ancient history, and forensic science. Customized study plans for all levels.",
                    new BigDecimal("90.00"), ServicePriceUnit.HOURLY, ServiceMode.REMOTE,
                    USA, US_CA, new BigDecimal("33.5950"), new BigDecimal("-117.8311"), "Crystal Cove, CA, USA",
                    null, "velma@mysterymachine.com", true,
                    WEEKDAYS_AM_PM);

            // data analysis — any day, mornings+afternoons
            created += create(velmaAccount.getId(),
                    "data-analysis-velma02",
                    "Data Analysis & Reports",
                    "Professional data analysis, report writing, and evidence compilation for research projects.",
                    "Specialized in anomaly detection and pattern recognition. Deliverables include full written reports with citations.",
                    new BigDecimal("800.00"), ServicePriceUnit.TOTAL, ServiceMode.REMOTE,
                    USA, US_CA, new BigDecimal("33.5950"), new BigDecimal("-117.8311"), "Crystal Cove, CA, USA",
                    null, "velma@mysterymachine.com", true,
                    ALL_DAYS_AM_PM);
        }

        // Bob Dylan — music lessons (Fri/Sat/Sun, afternoons+evenings)
        if (dylanAccount != null) {
            created += create(dylanAccount.getId(),
                    "guitar-lessons-bd01",
                    "Acoustic Guitar Lessons",
                    "Learn folk, blues, and acoustic guitar techniques from an experienced musician. In-person or online.",
                    "Lessons tailored for beginners to advanced players. Covers fingerpicking, chord theory, songwriting basics. Flexible scheduling.",
                    new BigDecimal("120.00"), ServicePriceUnit.PER_SESSION, ServiceMode.BOTH,
                    USA, US_NY, new BigDecimal("40.7335"), new BigDecimal("-74.0027"), "Greenwich Village, New York, NY, USA",
                    "(212) 555-0111", null, true,
                    FRI_SAT_SUN_PM_EVE);

            // songwriting coaching — weekdays, mornings+afternoons
            created += create(dylanAccount.getId(),
                    "songwriting-coaching-bd02",
                    "Songwriting Coaching",
                    "One-on-one songwriting coaching — develop your voice, craft better lyrics, and structure compelling songs.",
                    "Monthly package includes 4 sessions + unlimited feedback via email. Portfolio review available.",
                    new BigDecimal("400.00"), ServicePriceUnit.MONTHLY, ServiceMode.REMOTE,
                    USA, US_NY, new BigDecimal("40.7335"), new BigDecimal("-74.0027"), "Greenwich Village, New York, NY, USA",
                    "(212) 555-0111", null, true,
                    WEEKDAYS_AM_PM);
        }

        // Uri — startup mentoring (weekdays, mornings+afternoons)
        if (uriAccount != null) {
            created += create(uriAccount.getId(),
                    "startup-mentoring-uri01",
                    "Startup Mentoring Session",
                    "One-on-one mentoring for early-stage startup founders. Problem validation, growth strategy, and investor pitch review.",
                    "Author of 'Fall in Love with the Problem'. Founder of Waze. Session includes pre-call questionnaire and follow-up notes.",
                    new BigDecimal("500.00"), ServicePriceUnit.PER_SESSION, ServiceMode.REMOTE,
                    USA, US_NY, new BigDecimal("40.7128"), new BigDecimal("-74.0060"), "New York, NY, USA",
                    null, "uri@levine.vc", true,
                    WEEKDAYS_AM_PM);
        }

        // John Doe — home services (Mon–Sat, mornings+afternoons)
        if (johndoeAccount != null) {
            created += create(johndoeAccount.getId(),
                    "home-renovation-jd01",
                    "Home Renovation & Carpentry",
                    "General carpentry, furniture assembly, and small home renovations in Queens, New York.",
                    "10+ years experience with residential projects. Budget estimate provided before work begins. Available weekdays and Saturdays.",
                    new BigDecimal("250.00"), ServicePriceUnit.DAILY, ServiceMode.ON_SITE,
                    USA, US_NY, new BigDecimal("40.7282"), new BigDecimal("-73.7949"), "Queens, New York, NY, USA",
                    "(718) 555-0001", null, true,
                    MON_SAT_AM_PM);
        }

        // Spider-Man / Avengers universe
        Account peterAccount   = accountRepository.findByUsername("peter@dailybugle.com").orElse(null);
        Account tonyAccount    = accountRepository.findByUsername("tony@starkindustries.com").orElse(null);
        Account natashaAccount = accountRepository.findByUsername("natasha@avengers.org").orElse(null);

        // Peter — photography (Fri/Sat/Sun, afternoons+evenings)
        if (peterAccount != null) {
            created += create(peterAccount.getId(),
                    "freelance-photography-pp01",
                    "Freelance Photography — Action Shots",
                    "Professional action and event photography in the NYC area. Specializing in fast-moving subjects.",
                    "I have a... unique ability to capture shots from angles most photographers can't reach. Portfolio available on request. " +
                    "Available evenings and weekends (school schedule permitting).",
                    new BigDecimal("75.00"), ServicePriceUnit.HOURLY, ServiceMode.ON_SITE,
                    USA, US_NY, new BigDecimal("40.7534"), new BigDecimal("-73.9878"), "New York, NY, USA",
                    null, "peter@dailybugle.com", true,
                    FRI_SAT_SUN_PM_EVE);
        }

        // Tony Stark — advisory (weekdays, all shifts)
        if (tonyAccount != null) {
            created += create(tonyAccount.getId(),
                    "startup-tech-advisory-ts01",
                    "Stark Industries Tech Advisory",
                    "One-on-one advisory sessions with Tony Stark on breakthrough technology, clean energy, and AI/robotics strategy.",
                    "Not your average consulting. I built an AI butler, a flying suit, and saved the world a few times. " +
                    "Sessions include hands-on lab time at Stark Tower. NDA required.",
                    new BigDecimal("5000.00"), ServicePriceUnit.PER_SESSION, ServiceMode.BOTH,
                    USA, US_NY, new BigDecimal("40.7527"), new BigDecimal("-73.9772"), "Stark Tower, Midtown, New York, NY, USA",
                    null, "tony@starkindustries.com", true,
                    WEEKDAYS_ALL);
        }

        // Natasha — self-defense (Mon–Sat, mornings+afternoons)
        if (natashaAccount != null) {
            created += create(natashaAccount.getId(),
                    "self-defense-training-nr01",
                    "Advanced Self-Defense Training",
                    "Personal self-defense and tactical awareness training. Learn from the best — literally.",
                    "Former intelligence operative offering civilian-adapted self-defense techniques. " +
                    "De-escalation, situational awareness, and hand-to-hand fundamentals. No prior experience needed.",
                    new BigDecimal("200.00"), ServicePriceUnit.PER_SESSION, ServiceMode.ON_SITE,
                    USA, US_NY, new BigDecimal("40.7623"), new BigDecimal("-73.9950"), "Hell's Kitchen, New York, NY, USA",
                    null, "natasha@avengers.org", true,
                    MON_SAT_AM_PM);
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
                       String countryCode, String regionCode,
                       BigDecimal lat, BigDecimal lng, String formattedAddress,
                       String contactPhone, String contactEmail,
                       boolean showProvider,
                       List<AvailabilityRule> availabilityRules) {
        // Build ContactInfo from legacy phone/email strings
        List<String> phones = contactPhone != null ? List.of(contactPhone) : List.of();
        List<String> emails = contactEmail != null ? List.of(contactEmail) : List.of();
        ContactInfo contactInfo = new ContactInfo(phones, emails);
        var existing = serviceRepository.findBySlug(slug);
        if (existing.isPresent()) {
            indexServiceUseCase.execute(existing.get());
            return 0;
        }

        var personOpt = personRepository.findByAccountId(ownerAccountId);
        if (personOpt.isEmpty()) return 0;
        Alias ownerAlias = personOpt.get().getAlias();
        String ownerAliasName = personOpt.get().getAliasName();

        Address address = createAddress(countryCode, regionCode, lat, lng, formattedAddress);

        Service service = Service.builder()
            .id(null)
            .slug(slug)
            .ownerAccountId(ownerAccountId)
            .ownerAlias(ownerAlias)
            .title(title)
            .description(description)
            .additionalInfo(additionalInfo)
            .price(price)
            .currency("USD")
            .priceUnit(priceUnit)
            .status(ServiceStatus.ACTIVE)
            .mode(mode)
            .place(null)
            .address(address)
            .contactInfo(contactInfo)
            .showProvider(showProvider)
            .listedOnProfile(true)
            .photoUrls(null)
            .createdAt(null)
            .updatedAt(null)
            .sessionDurationMinutes(null)
            .negotiable(false)
            .availabilityNote(null)
            .availabilityRules(availabilityRules)
            .availabilityOverrides(null)
            .category(null)
            .reviewSummary(null)
            .build();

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

    private static List<AvailabilityRule> weekdayRules(LocalTime start, LocalTime end) {
        return rules(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY), start, end);
    }

    private static List<AvailabilityRule> rules(List<DayOfWeek> days, LocalTime start, LocalTime end) {
        return days.stream()
                .map(day -> AvailabilityRule.builder().dayOfWeek(day).startTime(start).endTime(end).build())
                .toList();
    }

    /**
     * Creates an Address using EntityManager directly, ensuring managed JPA entities
     * are used (same pattern as DevLocationDataInitializer). Returns a minimal domain
     * Address whose ID can be used as an FK reference by ServiceMapper.
     */
    private Address createAddress(String countryCode, String regionCode,
                                  BigDecimal lat, BigDecimal lng, String formatted) {
        try {
            CountryEntity country = em.find(CountryEntity.class, countryCode);
            if (country == null) {
                logger.warn("Country '{}' not found — service will have no address", countryCode);
                return null;
            }
            RegionEntity region = regionCode != null ? em.find(RegionEntity.class, regionCode) : null;

            AddressEntity addr = new AddressEntity();
            addr.setCountryEntity(country);
            addr.setRegionEntity(region);
            addr.setLatitude(lat);
            addr.setLongitude(lng);
            addr.setFormattedAddress(formatted);
            em.persist(addr);
            em.flush(); // ensure the ID is assigned before we read it

            return Address.builder()
                    .id(addr.getId())
                    .latitude(lat)
                    .longitude(lng)
                    .formattedAddress(formatted)
                    .build();
        } catch (Exception e) {
            logger.warn("Could not create address for service: {}", e.getMessage());
            return null;
        }
    }
}
