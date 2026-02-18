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
import com.wheres.api.event.domain.model.VinculationMode;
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

        // 7. LA 2028 Olympics - hierarquia parent/child showcase
        // Demonstrates: VinculationMode, parentAliasName, childEventAliasName, locationName
        if (usa != null && california != null) {
            created += createOlympics2028Scenario(
                    fredAccount, velmaAccount, shaggyAccount, usa, california, now);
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

    // =========================================================================
    // LA 2028 Olympics – hierarchy showcase
    // =========================================================================

    /**
     * Creates the full Olympics 2028 parent/child hierarchy:
     * <ul>
     *   <li>1 parent event with {@link VinculationMode#MODERATED}</li>
     *   <li>6 child events (already approved by the organizer)</li>
     *   <li>Parent schedule mixing child-event links and plain-text items</li>
     * </ul>
     *
     * <p>All dates are relative to {@code now} so the scenario remains visible
     * whenever the dev server starts. Child events always start before or during
     * the parent window so date-grouping headers appear in the timeline.</p>
     */
    private int createOlympics2028Scenario(Account fred, Account velma, Account shaggy,
                                           Country usa, Region california,
                                           LocalDateTime now) {
        final String PARENT_ALIAS = "la2028";
        int created = 0;

        // ── Child events ──────────────────────────────────────────────────────

        // 1. Opening Ceremony — Day 0, 20:00 @ SoFi Stadium
        LocalDateTime openingStart = now.plusDays(60).withHour(20).withMinute(0).withSecond(0).withNano(0);
        Event opening = createChildEvent(
                "la2028opening",
                "Opening Ceremony — LA 2028",
                "The spectacular show that marks the start of the Games. 206 delegations parade through SoFi Stadium in Inglewood.",
                fred, usa, california,
                "SoFi Stadium, 1001 Stadium Dr, Inglewood, CA 90301",
                new BigDecimal("33.9534"), new BigDecimal("-118.3387"),
                EventType.PRESENTIAL, EventStatus.PUBLISHED,
                openingStart, openingStart.plusHours(3), 100000, PARENT_ALIAS
        );
        if (opening != null) {
            created++;
            addScheduleIfEmpty(opening, List.of(
                    buildItem("Parade of Nations",
                            "206 countries parade in alphabetical order",
                            openingStart, openingStart.plusHours(2), 0,
                            List.of(participant(null, "Thomas Bach (IOC)"))),
                    buildItem("Lighting of the Olympic Cauldron", null,
                            openingStart.plusHours(2), openingStart.plusHours(2).plusMinutes(30), 1,
                            List.of(participant(null, "Honored athlete"))),
                    buildItem("Cultural Spectacular",
                            "Live performances by Los Angeles artists and international guests",
                            openingStart.plusHours(2).plusMinutes(30), openingStart.plusHours(3), 2,
                            List.of())
            ));
        }

        // 2. Swimming — Men's 100m Freestyle Final @ LA84 Aquatic Center — Day 3, 10:00
        LocalDateTime swimmingStart = now.plusDays(63).withHour(10).withMinute(0).withSecond(0).withNano(0);
        Event swimming = createChildEvent(
                "la2028swimming100m",
                "Swimming — Men's 100m Freestyle Final",
                "The world's fastest swimmers race for Olympic gold at the LA84 Foundation Aquatic Center.",
                velma, usa, california,
                "LA84 Foundation Aquatic Center, 3980 Bill Robertson Ln, Los Angeles, CA 90037",
                new BigDecimal("34.0141"), new BigDecimal("-118.2879"),
                EventType.PRESENTIAL, EventStatus.PUBLISHED,
                swimmingStart, swimmingStart.plusHours(2), 8000, PARENT_ALIAS
        );
        if (swimming != null) {
            created++;
            addScheduleIfEmpty(swimming, List.of(
                    buildItem("Finalists warm-up", null,
                            swimmingStart, swimmingStart.plusMinutes(30), 0, List.of()),
                    buildItem("Men's 100m Freestyle Final",
                            "8 swimmers, 50 meters of glory",
                            swimmingStart.plusMinutes(30), swimmingStart.plusMinutes(35), 1,
                            List.of(participant(null, "Caeleb Dressel"),
                                    participant(null, "Kyle Chalmers"),
                                    participant(null, "David Popovici"))),
                    buildItem("Medal Ceremony — Swimming", null,
                            swimmingStart.plusMinutes(35), swimmingStart.plusHours(1), 2, List.of())
            ));
        }

        // 3. Athletics — Men's 100m Final @ LA Memorial Coliseum — Day 5, 21:30
        LocalDateTime sprintStart = now.plusDays(65).withHour(21).withMinute(30).withSecond(0).withNano(0);
        Event sprint = createChildEvent(
                "la2028sprint100m",
                "Athletics — Men's 100m Final",
                "The fastest race on earth at the legendary Los Angeles Memorial Coliseum. Who will be the world's fastest man?",
                fred, usa, california,
                "Los Angeles Memorial Coliseum, 3911 S Figueroa St, Los Angeles, CA 90037",
                new BigDecimal("34.0141"), new BigDecimal("-118.2879"),
                EventType.PRESENTIAL, EventStatus.PUBLISHED,
                sprintStart, sprintStart.plusHours(1), 77500, PARENT_ALIAS
        );
        if (sprint != null) {
            created++;
            addScheduleIfEmpty(sprint, List.of(
                    buildItem("100m Semifinals", null,
                            sprintStart, sprintStart.plusMinutes(20), 0, List.of()),
                    buildItem("Men's 100m Final",
                            "The fastest man on the planet — 10 seconds of pure glory",
                            sprintStart.plusMinutes(30), sprintStart.plusMinutes(32), 1,
                            List.of(participant(null, "Marcell Jacobs"),
                                    participant(null, "Noah Lyles"),
                                    participant(null, "Ferdinand Omanyala"))),
                    buildItem("Medal Ceremony — 100m", null,
                            sprintStart.plusMinutes(45), sprintStart.plusHours(1), 2, List.of())
            ));
        }

        // 4. Women's Football Final @ Rose Bowl — Day 12, 14:00
        LocalDateTime soccerStart = now.plusDays(72).withHour(14).withMinute(0).withSecond(0).withNano(0);
        Event soccer = createChildEvent(
                "la2028soccer",
                "Women's Football — Olympic Final",
                "Olympic women's football gold at the historic Rose Bowl in Pasadena — the home of the 1994 World Cup final.",
                shaggy, usa, california,
                "Rose Bowl Stadium, 1001 Rose Bowl Dr, Pasadena, CA 91103",
                new BigDecimal("34.1614"), new BigDecimal("-118.1679"),
                EventType.PRESENTIAL, EventStatus.PUBLISHED,
                soccerStart, soccerStart.plusHours(2).plusMinutes(30), 90888, PARENT_ALIAS
        );
        if (soccer != null) {
            created++;
            addScheduleIfEmpty(soccer, List.of(
                    buildItem("First Half", null,
                            soccerStart, soccerStart.plusMinutes(50), 0, List.of()),
                    buildItem("Half Time", null,
                            soccerStart.plusMinutes(50), soccerStart.plusHours(1).plusMinutes(5), 1, List.of()),
                    buildItem("Second Half", null,
                            soccerStart.plusHours(1).plusMinutes(5), soccerStart.plusHours(2), 2, List.of()),
                    buildItem("Medal Ceremony — Women's Football", null,
                            soccerStart.plusHours(2), soccerStart.plusHours(2).plusMinutes(30), 3, List.of())
            ));
        }

        // 5. Men's Basketball Final @ Crypto.com Arena — Day 14, 18:00
        LocalDateTime basketStart = now.plusDays(74).withHour(18).withMinute(0).withSecond(0).withNano(0);
        Event basket = createChildEvent(
                "la2028basketball",
                "Men's Basketball — Olympic Final",
                "The world's best players compete for Olympic gold at Crypto.com Arena. The most anticipated final of the Games.",
                velma, usa, california,
                "Crypto.com Arena, 1111 S Figueroa St, Los Angeles, CA 90015",
                new BigDecimal("34.0430"), new BigDecimal("-118.2673"),
                EventType.PRESENTIAL, EventStatus.PUBLISHED,
                basketStart, basketStart.plusHours(3), 20000, PARENT_ALIAS
        );
        if (basket != null) {
            created++;
            addScheduleIfEmpty(basket, List.of(
                    buildItem("1st Quarter", null,
                            basketStart, basketStart.plusMinutes(30), 0, List.of()),
                    buildItem("2nd Quarter", null,
                            basketStart.plusMinutes(30), basketStart.plusHours(1), 1, List.of()),
                    buildItem("Half Time", null,
                            basketStart.plusHours(1), basketStart.plusHours(1).plusMinutes(15), 2, List.of()),
                    buildItem("3rd & 4th Quarters", null,
                            basketStart.plusHours(1).plusMinutes(15), basketStart.plusHours(2).plusMinutes(30), 3,
                            List.of()),
                    buildItem("Medal Ceremony — Basketball", null,
                            basketStart.plusHours(2).plusMinutes(30), basketStart.plusHours(3), 4, List.of())
            ));
        }

        // 6. Closing Ceremony @ SoFi Stadium — Day 16, 20:00
        LocalDateTime closingStart = now.plusDays(76).withHour(20).withMinute(0).withSecond(0).withNano(0);
        Event closing = createChildEvent(
                "la2028closing",
                "Closing Ceremony — LA 2028",
                "The final spectacular of the Los Angeles 2028 Olympic Games. Handover of the Olympic flame to Brisbane 2032.",
                fred, usa, california,
                "SoFi Stadium, 1001 Stadium Dr, Inglewood, CA 90301",
                new BigDecimal("33.9534"), new BigDecimal("-118.3387"),
                EventType.PRESENTIAL, EventStatus.PUBLISHED,
                closingStart, closingStart.plusHours(3), 100000, PARENT_ALIAS
        );
        if (closing != null) {
            created++;
            addScheduleIfEmpty(closing, List.of(
                    buildItem("Parade of Medalists", "Athletes from all sports celebrate the Games",
                            closingStart, closingStart.plusHours(1), 0, List.of()),
                    buildItem("IOC Closing Address", null,
                            closingStart.plusHours(1), closingStart.plusHours(1).plusMinutes(30), 1,
                            List.of(participant(null, "Thomas Bach (IOC)"))),
                    buildItem("Olympic Flag Handover — Brisbane 2032",
                            "Official transfer of the Olympic flag to the Brisbane organizing committee",
                            closingStart.plusHours(1).plusMinutes(30), closingStart.plusHours(2), 2, List.of()),
                    buildItem("Closing Show", "Local and international artists celebrate Los Angeles",
                            closingStart.plusHours(2), closingStart.plusHours(3), 3, List.of())
            ));
        }

        // ── Parent event (MODERATED) ───────────────────────────────────────────
        // Schedule mixes: plain-text items (locationName only) + child-event links
        LocalDateTime olympicsStart = now.plusDays(60).withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime olympicsEnd   = now.plusDays(76).withHour(23).withMinute(59).withSecond(0).withNano(0);

        Event olympics = createParentEvent(
                PARENT_ALIAS,
                "Los Angeles 2028 Olympic Games",
                "Los Angeles 2028 Summer Olympics — 16 days, 10,500 athletes, 206 countries and 329 events across 32 sports.",
                fred, usa, california,
                "Los Angeles, California, USA",
                new BigDecimal("34.0522"), new BigDecimal("-118.2437"),
                EventType.PRESENTIAL, EventStatus.PUBLISHED,
                olympicsStart, olympicsEnd, null,
                VinculationMode.MODERATED
        );
        if (olympics != null) {
            created++;
            addScheduleIfEmpty(olympics, List.of(

                // Day 0 — plain text item with locationName (no child event linked)
                buildItemWithLocation(
                        "Athlete & Press Accreditation",
                        "Accreditation begins for all delegations and international media",
                        olympicsStart, olympicsStart.plusDays(2), 0,
                        "LA Convention Center, West Hall — 1201 S Figueroa St",
                        List.of()
                ),

                // Day 0 — child event link: Opening Ceremony
                buildLinkedItem(
                        "Opening Ceremony",
                        "Live broadcast to over 3 billion people worldwide",
                        openingStart, openingStart.plusHours(3), 1,
                        "la2028opening", "SoFi Stadium, Inglewood"
                ),

                // Day 3 — child event link: Swimming
                buildLinkedItem(
                        "Swimming — Men's 100m Freestyle Final",
                        "One of the most anticipated events in Olympic swimming",
                        swimmingStart, swimmingStart.plusHours(2), 2,
                        "la2028swimming100m", "LA84 Aquatic Center"
                ),

                // Day 5 — child event link: Athletics
                buildLinkedItem(
                        "Athletics — Men's 100m Final",
                        "The fastest and most watched event of the entire Games",
                        sprintStart, sprintStart.plusHours(1), 3,
                        "la2028sprint100m", "LA Memorial Coliseum"
                ),

                // Day 10 — plain text item with location (no child event)
                buildItemWithLocation(
                        "Artistic Gymnastics — Team Final",
                        "All apparatus in play at the same time — the most thrilling gymnastics event",
                        now.plusDays(70).withHour(15).withMinute(0), now.plusDays(70).withHour(18).withMinute(0), 4,
                        "Pauley Pavilion, UCLA — 301 Westwood Plaza, Los Angeles",
                        List.of()
                ),

                // Day 12 — child event link: Women's Football
                buildLinkedItem(
                        "Women's Football — Gold Medal Match",
                        "The most anticipated match in Olympic women's football",
                        soccerStart, soccerStart.plusHours(2).plusMinutes(30), 5,
                        "la2028soccer", "Rose Bowl, Pasadena"
                ),

                // Day 14 — child event link: Basketball
                buildLinkedItem(
                        "Men's Basketball — Gold Medal Game",
                        "Dream Team vs. ? — the world's best players competing for Olympic gold",
                        basketStart, basketStart.plusHours(3), 6,
                        "la2028basketball", "Crypto.com Arena, Los Angeles"
                ),

                // Day 16 — child event link: Closing Ceremony
                buildLinkedItem(
                        "Closing Ceremony",
                        "End of the Games and handover of the flame to Brisbane 2032",
                        closingStart, closingStart.plusHours(3), 7,
                        "la2028closing", "SoFi Stadium, Inglewood"
                )
            ));
        }

        return created;
    }

    /**
     * Creates a child event with its parent reference already set and approved.
     * Uses a standalone address (no linked Place entity).
     */
    private Event createChildEvent(String aliasName, String name, String description,
                                   Account owner, Country country, Region region,
                                   String formattedAddress, BigDecimal lat, BigDecimal lng,
                                   EventType eventType, EventStatus status,
                                   LocalDateTime startDate, LocalDateTime endDate,
                                   Integer capacity, String parentAliasName) {
        if (eventRepository.findByAliasName(aliasName).isPresent()) {
            return null;
        }
        Alias alias = Alias.builder().aliasName(aliasName).aliasType(AliasType.EVENT).build();
        Profile profile = new Profile();
        profile.setName(name);
        profile.setDescription(description);

        Address address = Address.builder()
                .country(country).region(region)
                .formattedAddress(formattedAddress)
                .latitude(lat).longitude(lng)
                .build();
        Address savedAddress = addressRepository.save(address);

        Event event = Event.builder()
                .alias(alias).profile(profile)
                .ownerAccountId(owner.getId())
                .address(savedAddress)
                .eventType(eventType).status(status)
                .startDate(startDate).endDate(endDate)
                .capacity(capacity)
                .parentAliasName(parentAliasName)
                .parentApproved(true)
                .build();

        Event saved = eventRepository.save(event);
        logger.info("Created child event: @{} → parent @{}", aliasName, parentAliasName);
        return saved;
    }

    /**
     * Creates a top-level (parent) event with a configurable {@link VinculationMode}.
     */
    private Event createParentEvent(String aliasName, String name, String description,
                                    Account owner, Country country, Region region,
                                    String formattedAddress, BigDecimal lat, BigDecimal lng,
                                    EventType eventType, EventStatus status,
                                    LocalDateTime startDate, LocalDateTime endDate,
                                    Integer capacity, VinculationMode vinculationMode) {
        if (eventRepository.findByAliasName(aliasName).isPresent()) {
            return null;
        }
        Alias alias = Alias.builder().aliasName(aliasName).aliasType(AliasType.EVENT).build();
        Profile profile = new Profile();
        profile.setName(name);
        profile.setDescription(description);

        Address address = Address.builder()
                .country(country).region(region)
                .formattedAddress(formattedAddress)
                .latitude(lat).longitude(lng)
                .build();
        Address savedAddress = addressRepository.save(address);

        Event event = Event.builder()
                .alias(alias).profile(profile)
                .ownerAccountId(owner.getId())
                .address(savedAddress)
                .eventType(eventType).status(status)
                .startDate(startDate).endDate(endDate)
                .capacity(capacity)
                .vinculationMode(vinculationMode)
                .build();

        Event saved = eventRepository.save(event);
        logger.info("Created parent event: @{} [{}]", aliasName, vinculationMode);
        return saved;
    }

    /**
     * Builds a schedule item that links to a child event.
     * The presenter resolves the child event alias at read time and enriches
     * the card with the child event's name, photo and address.
     */
    private ScheduleItem buildLinkedItem(String name, String description,
                                         LocalDateTime start, LocalDateTime end,
                                         int orderIndex,
                                         String childEventAliasName, String locationName) {
        ScheduleItem item = new ScheduleItem();
        item.setName(name);
        item.setDescription(description);
        item.setStartDateTime(start);
        item.setEndDateTime(end);
        item.setOrderIndex(orderIndex);
        item.setChildEventAliasName(childEventAliasName);
        item.setLocationName(locationName);
        item.setParticipants(List.of());
        return item;
    }

    /**
     * Builds a plain-text schedule item with an optional location label override.
     */
    private ScheduleItem buildItemWithLocation(String name, String description,
                                               LocalDateTime start, LocalDateTime end,
                                               int orderIndex, String locationName,
                                               List<ScheduleParticipant> participants) {
        ScheduleItem item = buildItem(name, description, start, end, orderIndex, participants);
        item.setLocationName(locationName);
        return item;
    }

    private void assignEventOrganizerRole(Account account) {
        if (!account.getRoles().contains(Role.ROLE_EVENT_ORGANIZER)) {
            account.addRole(Role.ROLE_EVENT_ORGANIZER);
            accountRepository.save(account);
            logger.info("Assigned ROLE_EVENT_ORGANIZER to {}", account.getUsername());
        }
    }
}
