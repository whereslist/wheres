package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.domain.repository.AddressRepository;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.country.domain.repository.CountryRepository;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.model.EventStatus;
import com.wheres.api.event.domain.model.EventType;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.region.domain.repository.RegionRepository;
import com.wheres.api.shared.feature.domain.entity.Profile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@org.springframework.context.annotation.Profile("dev")
@Order(3)
public class DevEventDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevEventDataInitializer.class);

    private static final String USA_COUNTRY_CODE = "USA";
    private static final String CALIFORNIA_REGION_CODE = "US-CA";
    private static final BigDecimal CRYSTAL_COVE_LAT = new BigDecimal("33.5669");
    private static final BigDecimal CRYSTAL_COVE_LNG = new BigDecimal("-117.8340");

    private final EventRepository eventRepository;
    private final AccountRepository accountRepository;
    private final PlaceRepository placeRepository;
    private final AddressRepository addressRepository;
    private final CountryRepository countryRepository;
    private final RegionRepository regionRepository;

    public DevEventDataInitializer(EventRepository eventRepository,
                                    AccountRepository accountRepository,
                                    PlaceRepository placeRepository,
                                    AddressRepository addressRepository,
                                    CountryRepository countryRepository,
                                    RegionRepository regionRepository) {
        this.eventRepository = eventRepository;
        this.accountRepository = accountRepository;
        this.placeRepository = placeRepository;
        this.addressRepository = addressRepository;
        this.countryRepository = countryRepository;
        this.regionRepository = regionRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Checking test events...");

        Account fredAccount = accountRepository.findByUsername("fred@mysterymachine.com").orElse(null);
        Account velmaAccount = accountRepository.findByUsername("velma@mysterymachine.com").orElse(null);
        Account shaggyAccount = accountRepository.findByUsername("shaggy@mysterymachine.com").orElse(null);

        if (fredAccount == null || velmaAccount == null || shaggyAccount == null) {
            logger.warn("Test accounts not found. Skipping event creation.");
            return;
        }

        Place museumPlace = placeRepository.findByAliasName("crystalcovemuseum").orElse(null);
        Place beachPlace = placeRepository.findByAliasName("crystalcovebeach").orElse(null);
        Place mansionPlace = placeRepository.findByAliasName("creepymansion").orElse(null);
        Place squarePlace = placeRepository.findByAliasName("crystalcovesquare").orElse(null);

        Country usa = countryRepository.findByCountryCode(USA_COUNTRY_CODE).orElse(null);
        Region california = usa != null
                ? regionRepository.findByRegionCodeAndCountry(CALIFORNIA_REGION_CODE, usa).orElse(null)
                : null;

        LocalDateTime now = LocalDateTime.now();
        int created = 0;

        // 1. Mystery Night at the Museum - at the museum, organized by Fred
        if (museumPlace != null) {
            created += createEventAtPlace(
                    "mysterynightatmuseum",
                    "Mystery Night at the Museum",
                    "Join us for a spooky night tour of the Crystal Cove Museum! Flashlights required, courage optional.",
                    fredAccount,
                    museumPlace,
                    EventType.PRESENTIAL,
                    EventStatus.PUBLISHED,
                    now.plusDays(7).withHour(20).withMinute(0),
                    now.plusDays(7).withHour(23).withMinute(0),
                    50
            );
        }

        // 2. Scooby-Doo Fan Meetup - at the town square, organized by Shaggy
        if (squarePlace != null) {
            created += createEventAtPlace(
                    "scoobyfanmeetup",
                    "Scooby-Doo Fan Meetup",
                    "Like, bring your dogs and come hang out! There will be Scooby Snacks for everyone. Ruh-roh!",
                    shaggyAccount,
                    squarePlace,
                    EventType.PRESENTIAL,
                    EventStatus.PUBLISHED,
                    now.plusDays(14).withHour(15).withMinute(0),
                    now.plusDays(14).withHour(19).withMinute(0),
                    100
            );
        }

        // 3. Haunted Mansion Investigation - at the mansion, organized by Velma
        if (mansionPlace != null) {
            created += createEventAtPlace(
                    "mansioninvestigation",
                    "Haunted Mansion Investigation",
                    "Jinkies! Let's investigate the strange lights at the Creepy Old Mansion. Bring your magnifying glasses!",
                    velmaAccount,
                    mansionPlace,
                    EventType.PRESENTIAL,
                    EventStatus.PUBLISHED,
                    now.plusDays(3).withHour(21).withMinute(0),
                    now.plusDays(3).withHour(23).withMinute(59),
                    20
            );
        }

        // 4. Virtual Mystery Solving Workshop - online, organized by Velma
        created += createOnlineEvent(
                "virtualmysteryworkshop",
                "Virtual Mystery Solving Workshop",
                "Learn deduction with Velma! Fingerprint analysis, mask removal techniques, and villain monologue tips.",
                velmaAccount,
                EventType.ONLINE,
                EventStatus.PUBLISHED,
                now.plusDays(5).withHour(18).withMinute(0),
                now.plusDays(5).withHour(20).withMinute(0),
                null
        );

        // 5. Beach Bonfire & Clue Hunt - at the beach, organized by Fred
        if (beachPlace != null) {
            created += createEventAtPlace(
                    "beachbonfirecluehunt",
                    "Beach Bonfire & Clue Hunt",
                    "A fun evening at Crystal Cove Beach! Bonfire, s'mores, and a mystery clue hunt along the shore.",
                    fredAccount,
                    beachPlace,
                    EventType.PRESENTIAL,
                    EventStatus.PUBLISHED,
                    now.plusDays(10).withHour(18).withMinute(30),
                    now.plusDays(10).withHour(22).withMinute(0),
                    40
            );
        }

        // 6. Crystal Cove Food Festival - standalone address, organized by Shaggy
        if (usa != null && california != null) {
            created += createEventWithAddress(
                    "crystalcovefoodfest",
                    "Crystal Cove Food Festival",
                    "Like, the most important event of the year! All-you-can-eat Scooby Snacks, giant sandwiches, and pizza!",
                    shaggyAccount,
                    usa,
                    california,
                    "Crystal Cove Fairgrounds, CA",
                    EventType.PRESENTIAL,
                    EventStatus.PUBLISHED,
                    now.plusDays(21).withHour(11).withMinute(0),
                    now.plusDays(21).withHour(21).withMinute(0),
                    200
            );
        }

        if (created > 0) {
            logger.info("Created {} new test event(s)", created);
        } else {
            logger.info("All test events already exist");
        }
    }

    private int createEventAtPlace(String aliasName, String name, String description,
                                    Account owner, Place place, EventType eventType,
                                    EventStatus status, LocalDateTime startDate,
                                    LocalDateTime endDate, Integer capacity) {
        if (eventRepository.findByAliasName(aliasName).isPresent()) {
            return 0;
        }

        Alias alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.EVENT)
                .build();

        Profile profile = new Profile();
        profile.setName(name);
        profile.setDescription(description);

        Event event = Event.builder()
                .alias(alias)
                .profile(profile)
                .ownerAccountId(owner.getId())
                .place(place)
                .eventType(eventType)
                .status(status)
                .startDate(startDate)
                .endDate(endDate)
                .capacity(capacity)
                .build();

        eventRepository.save(event);
        logger.info("Created test event: {} with alias @{} at place @{}", name, aliasName,
                place.getAliasName());
        return 1;
    }

    private int createOnlineEvent(String aliasName, String name, String description,
                                   Account owner, EventType eventType, EventStatus status,
                                   LocalDateTime startDate, LocalDateTime endDate, Integer capacity) {
        if (eventRepository.findByAliasName(aliasName).isPresent()) {
            return 0;
        }

        Alias alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.EVENT)
                .build();

        Profile profile = new Profile();
        profile.setName(name);
        profile.setDescription(description);

        Event event = Event.builder()
                .alias(alias)
                .profile(profile)
                .ownerAccountId(owner.getId())
                .eventType(eventType)
                .status(status)
                .startDate(startDate)
                .endDate(endDate)
                .capacity(capacity)
                .build();

        eventRepository.save(event);
        logger.info("Created test event: {} with alias @{} (online)", name, aliasName);
        return 1;
    }

    private int createEventWithAddress(String aliasName, String name, String description,
                                        Account owner, Country country, Region region,
                                        String formattedAddress, EventType eventType,
                                        EventStatus status, LocalDateTime startDate,
                                        LocalDateTime endDate, Integer capacity) {
        if (eventRepository.findByAliasName(aliasName).isPresent()) {
            return 0;
        }

        Alias alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.EVENT)
                .build();

        Profile profile = new Profile();
        profile.setName(name);
        profile.setDescription(description);

        Address address = Address.builder()
                .country(country)
                .region(region)
                .formattedAddress(formattedAddress)
                .latitude(CRYSTAL_COVE_LAT)
                .longitude(CRYSTAL_COVE_LNG)
                .build();
        Address savedAddress = addressRepository.save(address);

        Event event = Event.builder()
                .alias(alias)
                .profile(profile)
                .ownerAccountId(owner.getId())
                .address(savedAddress)
                .eventType(eventType)
                .status(status)
                .startDate(startDate)
                .endDate(endDate)
                .capacity(capacity)
                .build();

        eventRepository.save(event);
        logger.info("Created test event: {} with alias @{} at {}", name, aliasName, formattedAddress);
        return 1;
    }
}
