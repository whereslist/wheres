package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.model.Role;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.domain.repository.AddressRepository;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.country.domain.repository.CountryRepository;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.entity.ScheduleItem;
import com.wheres.api.event.domain.entity.ScheduleParticipant;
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
import java.util.List;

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

        // Assign EVENT_ORGANIZER role to accounts that will own events
        assignEventOrganizerRole(fredAccount);
        assignEventOrganizerRole(velmaAccount);
        assignEventOrganizerRole(shaggyAccount);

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
            LocalDateTime ev1Start = now.plusDays(7).withHour(20).withMinute(0);
            Event ev1 = createEventAtPlace(
                    "mysterynightatmuseum",
                    "Mystery Night at the Museum",
                    "Join us for a spooky night tour of the Crystal Cove Museum! Flashlights required, courage optional.",
                    fredAccount,
                    museumPlace,
                    EventType.PRESENTIAL,
                    EventStatus.PUBLISHED,
                    ev1Start,
                    now.plusDays(7).withHour(23).withMinute(0),
                    50
            );
            if (ev1 != null) {
                created++;
                addScheduleIfEmpty(ev1, List.of(
                        buildItem("Welcome & Introduction", null,
                                ev1Start, ev1Start.plusMinutes(30), 0,
                                List.of(participant("fred", "Fred Jones"))),
                        buildItem("Guided Museum Tour", "Explore the mysterious artifacts of Crystal Cove",
                                ev1Start.plusMinutes(30), ev1Start.plusHours(1).plusMinutes(30), 1,
                                List.of(participant("velma", "Velma Dinkley"),
                                        participant("daphne", "Daphne Blake"))),
                        buildItem("Mystery Investigation", "Solve the mystery of the missing exhibit",
                                ev1Start.plusHours(1).plusMinutes(30), ev1Start.plusHours(2).plusMinutes(30), 2,
                                List.of(participant("fred", "Fred Jones"),
                                        participant("velma", "Velma Dinkley"),
                                        participant(null, "Professor Wickles"))),
                        buildItem("Closing & Unmasking", null,
                                ev1Start.plusHours(2).plusMinutes(30), ev1Start.plusHours(3), 3,
                                List.of())
                ));
            }
        }

        // 2. Scooby-Doo Fan Meetup - at the town square, organized by Shaggy
        if (squarePlace != null) {
            LocalDateTime ev2Start = now.plusDays(14).withHour(15).withMinute(0);
            Event ev2 = createEventAtPlace(
                    "scoobyfanmeetup",
                    "Scooby-Doo Fan Meetup",
                    "Like, bring your dogs and come hang out! There will be Scooby Snacks for everyone. Ruh-roh!",
                    shaggyAccount,
                    squarePlace,
                    EventType.PRESENTIAL,
                    EventStatus.PUBLISHED,
                    ev2Start,
                    now.plusDays(14).withHour(19).withMinute(0),
                    100
            );
            if (ev2 != null) {
                created++;
                addScheduleIfEmpty(ev2, List.of(
                        buildItem("Meet & Greet", null,
                                ev2Start, ev2Start.plusHours(1), 0,
                                List.of(participant("shaggy", "Norville Rogers"),
                                        participant("scoobydoo", "Scooby Doo"))),
                        buildItem("Scooby Snack Eating Contest", "Like, whoever eats the most wins!",
                                ev2Start.plusHours(1), ev2Start.plusHours(2), 1,
                                List.of(participant("shaggy", "Norville Rogers"))),
                        buildItem("Costume Parade", null,
                                ev2Start.plusHours(2), ev2Start.plusHours(3), 2,
                                List.of()),
                        buildItem("Group Photo & Farewell", null,
                                ev2Start.plusHours(3), ev2Start.plusHours(4), 3,
                                List.of())
                ));
            }
        }

        // 3. Haunted Mansion Investigation - at the mansion, organized by Velma
        if (mansionPlace != null) {
            LocalDateTime ev3Start = now.plusDays(3).withHour(21).withMinute(0);
            Event ev3 = createEventAtPlace(
                    "mansioninvestigation",
                    "Haunted Mansion Investigation",
                    "Jinkies! Let's investigate the strange lights at the Creepy Old Mansion. Bring your magnifying glasses!",
                    velmaAccount,
                    mansionPlace,
                    EventType.PRESENTIAL,
                    EventStatus.PUBLISHED,
                    ev3Start,
                    now.plusDays(3).withHour(23).withMinute(59),
                    20
            );
            if (ev3 != null) {
                created++;
                addScheduleIfEmpty(ev3, List.of(
                        buildItem("Safety Briefing", "Equipment check and safety instructions",
                                ev3Start, ev3Start.plusMinutes(20), 0,
                                List.of(participant("velma", "Velma Dinkley"))),
                        buildItem("East Wing Investigation", null,
                                ev3Start.plusMinutes(20), ev3Start.plusHours(1).plusMinutes(20), 1,
                                List.of(participant("fred", "Fred Jones"),
                                        participant("daphne", "Daphne Blake"))),
                        buildItem("West Wing Investigation", null,
                                ev3Start.plusMinutes(20), ev3Start.plusHours(1).plusMinutes(20), 2,
                                List.of(participant("velma", "Velma Dinkley"),
                                        participant("shaggy", "Norville Rogers"),
                                        participant("scoobydoo", "Scooby Doo"))),
                        buildItem("Evidence Review & Debriefing", null,
                                ev3Start.plusHours(1).plusMinutes(30), ev3Start.plusHours(2).plusMinutes(59), 3,
                                List.of(participant("velma", "Velma Dinkley"),
                                        participant("fred", "Fred Jones"),
                                        participant(null, "Sheriff Stone")))
                ));
            }
        }

        // 4. Virtual Mystery Solving Workshop - online, organized by Velma
        {
            LocalDateTime ev4Start = now.plusDays(5).withHour(18).withMinute(0);
            Event ev4 = createOnlineEvent(
                    "virtualmysteryworkshop",
                    "Virtual Mystery Solving Workshop",
                    "Learn deduction with Velma! Fingerprint analysis, mask removal techniques, and villain monologue tips.",
                    velmaAccount,
                    EventType.ONLINE,
                    EventStatus.PUBLISHED,
                    ev4Start,
                    now.plusDays(5).withHour(20).withMinute(0),
                    null
            );
            if (ev4 != null) {
                created++;
                addScheduleIfEmpty(ev4, List.of(
                        buildItem("Introduction to Deduction", null,
                                ev4Start, ev4Start.plusMinutes(40), 0,
                                List.of(participant("velma", "Velma Dinkley"))),
                        buildItem("Fingerprint Analysis Workshop", "Hands-on fingerprint dusting techniques",
                                ev4Start.plusMinutes(40), ev4Start.plusHours(1).plusMinutes(20), 1,
                                List.of(participant("velma", "Velma Dinkley"),
                                        participant(null, "Dr. Benton Quest"))),
                        buildItem("Q&A Session", null,
                                ev4Start.plusHours(1).plusMinutes(20), ev4Start.plusHours(2), 2,
                                List.of(participant("velma", "Velma Dinkley")))
                ));
            }
        }

        // 5. Beach Bonfire & Clue Hunt - at the beach, organized by Fred
        if (beachPlace != null) {
            LocalDateTime ev5Start = now.plusDays(10).withHour(18).withMinute(30);
            Event ev5 = createEventAtPlace(
                    "beachbonfirecluehunt",
                    "Beach Bonfire & Clue Hunt",
                    "A fun evening at Crystal Cove Beach! Bonfire, s'mores, and a mystery clue hunt along the shore.",
                    fredAccount,
                    beachPlace,
                    EventType.PRESENTIAL,
                    EventStatus.PUBLISHED,
                    ev5Start,
                    now.plusDays(10).withHour(22).withMinute(0),
                    40
            );
            if (ev5 != null) created++;
        }

        // 6. Crystal Cove Food Festival - standalone address, organized by Shaggy
        if (usa != null && california != null) {
            LocalDateTime ev6Start = now.plusDays(21).withHour(11).withMinute(0);
            Event ev6 = createEventWithAddress(
                    "crystalcovefoodfest",
                    "Crystal Cove Food Festival",
                    "Like, the most important event of the year! All-you-can-eat Scooby Snacks, giant sandwiches, and pizza!",
                    shaggyAccount,
                    usa,
                    california,
                    "Crystal Cove Fairgrounds, CA",
                    EventType.PRESENTIAL,
                    EventStatus.PUBLISHED,
                    ev6Start,
                    now.plusDays(21).withHour(21).withMinute(0),
                    200
            );
            if (ev6 != null) created++;
        }

        if (created > 0) {
            logger.info("Created {} new test event(s)", created);
        } else {
            logger.info("All test events already exist");
        }
    }

    private Event createEventAtPlace(String aliasName, String name, String description,
                                    Account owner, Place place, EventType eventType,
                                    EventStatus status, LocalDateTime startDate,
                                    LocalDateTime endDate, Integer capacity) {
        if (eventRepository.findByAliasName(aliasName).isPresent()) {
            return null;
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

        Event saved = eventRepository.save(event);
        logger.info("Created test event: {} with alias @{} at place @{}", name, aliasName,
                place.getAliasName());
        return saved;
    }

    private Event createOnlineEvent(String aliasName, String name, String description,
                                   Account owner, EventType eventType, EventStatus status,
                                   LocalDateTime startDate, LocalDateTime endDate, Integer capacity) {
        if (eventRepository.findByAliasName(aliasName).isPresent()) {
            return null;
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

        Event saved = eventRepository.save(event);
        logger.info("Created test event: {} with alias @{} (online)", name, aliasName);
        return saved;
    }

    private Event createEventWithAddress(String aliasName, String name, String description,
                                        Account owner, Country country, Region region,
                                        String formattedAddress, EventType eventType,
                                        EventStatus status, LocalDateTime startDate,
                                        LocalDateTime endDate, Integer capacity) {
        if (eventRepository.findByAliasName(aliasName).isPresent()) {
            return null;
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

        Event saved = eventRepository.save(event);
        logger.info("Created test event: {} with alias @{} at {}", name, aliasName, formattedAddress);
        return saved;
    }

    // --- Schedule helpers ---

    private void addScheduleIfEmpty(Event event, List<ScheduleItem> items) {
        if (event.getScheduleItems() != null && !event.getScheduleItems().isEmpty()) {
            return;
        }
        event.setScheduleItems(items);
        eventRepository.save(event);
        logger.info("Added {} schedule items to event @{}", items.size(), event.getAliasName());
    }

    private ScheduleItem buildItem(String name, String description,
                                   LocalDateTime start, LocalDateTime end,
                                   int orderIndex, List<ScheduleParticipant> participants) {
        ScheduleItem item = new ScheduleItem();
        item.setName(name);
        item.setDescription(description);
        item.setStartDateTime(start);
        item.setEndDateTime(end);
        item.setOrderIndex(orderIndex);
        item.setParticipants(participants);
        return item;
    }

    private ScheduleParticipant participant(String aliasName, String personName) {
        return new ScheduleParticipant(aliasName, personName);
    }

    private void assignEventOrganizerRole(Account account) {
        if (!account.getRoles().contains(Role.ROLE_EVENT_ORGANIZER)) {
            account.addRole(Role.ROLE_EVENT_ORGANIZER);
            accountRepository.save(account);
            logger.info("Assigned ROLE_EVENT_ORGANIZER to {}", account.getUsername());
        }
    }
}
