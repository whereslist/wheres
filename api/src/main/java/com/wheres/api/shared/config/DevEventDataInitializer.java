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
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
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
    private static final BigDecimal CRYSTAL_COVE_LAT = new BigDecimal("33.5670");
    private static final BigDecimal CRYSTAL_COVE_LNG = new BigDecimal("-117.8260");

    private final EventRepository eventRepository;
    private final AccountRepository accountRepository;
    private final PlaceRepository placeRepository;
    private final AddressRepository addressRepository;
    private final CountryRepository countryRepository;
    private final RegionRepository regionRepository;
        private final PersonRepository personRepository;

        public DevEventDataInitializer(EventRepository eventRepository,
                                                                        AccountRepository accountRepository,
                                                                        PlaceRepository placeRepository,
                                                                        AddressRepository addressRepository,
                                                                        CountryRepository countryRepository,
                                                                        RegionRepository regionRepository,
                                                                        PersonRepository personRepository) {
                this.eventRepository = eventRepository;
                this.accountRepository = accountRepository;
                this.placeRepository = placeRepository;
                this.addressRepository = addressRepository;
                this.countryRepository = countryRepository;
                this.regionRepository = regionRepository;
                this.personRepository = personRepository;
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

        // 8. Greenwich Village folk/Beat Generation events
        created += createGreenwichVillageEvents(fredAccount, velmaAccount, shaggyAccount, usa, california, now);

        // 9. Uri Levine — investor showcase
        created += createUriLevineEvents(now);

        // 10. Spider-Man / Avengers events — temporal variety showcase
        created += createMarvelEvents(now);

        if (created > 0) {
            logger.info("Created {} new test event(s)", created);
        } else {
            logger.info("All test events already exist");
        }

        // Seed tags
        seedTagsIfEmpty("mysterynightatmuseum", List.of("Mystery", "Interactive", "Night Out", "Family Friendly", "Cosplay Welcome"));
        seedTagsIfEmpty("scoobyfanmeetup",      List.of("Fan Event", "Meetup", "Casual", "All Ages", "Autographs"));
        seedTagsIfEmpty("crystalcovefoodfest",  List.of("Food", "Street Food", "Outdoor", "Family Friendly", "Local Vendors"));
        seedTagsIfEmpty("folknightcafewha",     List.of("Live Music", "Acoustic", "Folk", "Intimate", "Limited Seats"));
        seedTagsIfEmpty("pitchnighturi",        List.of("Startup", "Pitch", "Networking", "Tech", "Investors"));
        seedTagsIfEmpty("urilevineqa",          List.of("Online", "Q&A", "Entrepreneurship", "Free", "Interactive"));
        seedTagsIfEmpty("avengerstrainingday",  List.of("Action", "Superhero", "Team Building", "Exclusive", "Outdoor"));
        seedTagsIfEmpty("mansioninvestigation", List.of("Mystery", "Night Tour", "Small Group", "Investigation", "18+"));
        seedTagsIfEmpty("beachbonfirecluehunt", List.of("Outdoor", "Beach", "Bonfire", "Family Friendly", "Games"));
        seedTagsIfEmpty("virtualmysteryworkshop", List.of("Online", "Workshop", "Educational", "Interactive", "Deduction"));
        seedTagsIfEmpty("scoobyfanmeetup",      List.of("Fan Event", "Meetup", "Casual", "All Ages", "Dogs Welcome"));
        seedTagsIfEmpty("fallinlovekeynote",    List.of("Keynote", "Entrepreneurship", "Startup", "Waze", "Inspiration"));
        seedTagsIfEmpty("wazelessonslive",      List.of("Startup", "Deep Dive", "Waze", "Product", "Growth"));
        seedTagsIfEmpty("uristartupweek",       List.of("Multi-day", "Startup", "Networking", "Investors", "NYC"));
        seedTagsIfEmpty("folkrevival",          List.of("Music", "Folk", "Historic", "Greenwich Village", "Multi-show"));
        seedTagsIfEmpty("beatpoetrynight",      List.of("Poetry", "Beat Generation", "Live", "Intimate", "Literary"));

        // Seed about texts
        seedAboutIfMissing("mansioninvestigation",
            "A fully immersive after-dark investigation night inside the legendary Creepy Mansion. " +
            "Small groups of 8-12 participants are led through sealed-off wings by an experienced guide, armed with basic detection tools and a list of clues left by Mystery Inc. " +
            "Suitable for adults only. Wear comfortable shoes and bring a flashlight.");
        seedAboutIfMissing("beachbonfirecluehunt",
            "An outdoor adventure that combines a clue hunt across Crystal Cove Beach with an evening bonfire and s'mores. " +
            "Teams race to solve a series of Mystery Inc.-style puzzles hidden among the tide pools and dunes. " +
            "Family-friendly and free to enter — just bring your competitive spirit.");
        seedAboutIfMissing("folkrevival",
            "The Greenwich Village Folk Revival is a multi-day celebration of the music, poetry, and spirit that defined early 1960s New York. " +
            "Shows are spread across Café Wha?, the Bitter End, and Washington Square Park, featuring both tribute acts and original folk artists. " +
            "Each venue brings a distinct atmosphere: intimate club sets, open-air jams, and late-night workshops on songwriting and acoustic guitar.");
        seedAboutIfMissing("beatpoetrynight",
            "An evening dedicated to the Beat Generation — the writers, poets, and artists who turned Greenwich Village into the capital of American counterculture. " +
            "Performers recite original and classic Beat poetry accompanied by live bass and bongos in the low-lit back room of Café Wha?. " +
            "Open mic slots available on a first-come, first-served basis. Dress for the era if you dare.");
        seedAboutIfMissing("uristartupweek",
            "Startup Week with Uri Levine is a 5-day deep-dive into the craft of building startups that solve real problems. " +
            "Uri Levine, co-founder of Waze and serial entrepreneur, leads workshops, roundtables, and Q&A sessions across three Manhattan venues. " +
            "Attendees also get access to a curated investor speed-dating session and the closing demo day, open to the public.");
        seedAboutIfMissing("crystalcovefoodfest",
            "Crystal Cove Food Fest is the town's annual celebration of local food vendors, home cooks, and regional cuisine. " +
            "Over 40 stalls line the Crystal Cove Square offering everything from Shaggy's famous sandwiches to seaside seafood and artisanal desserts. " +
            "Live music, cooking demos, and a best-in-show competition round out the day.");
        seedAboutIfMissing("folknightcafewha",
            "A weekly acoustic folk night curated by the Café Wha? house team, showcasing emerging singer-songwriters and established folk artists. " +
            "The intimate room holds just 80 people, so reserve early. Doors open at 7 PM, music starts at 8 PM sharp.");
        seedAboutIfMissing("mysterynightatmuseum",
            "The Crystal Cove Museum opens its doors after dark for an interactive mystery night inspired by real cases from the Mystery Inc. archives. " +
            "Visitors explore the galleries, find hidden clues among the exhibits, and compete to unmask the culprit before the clock runs out. " +
            "Costumes encouraged. Prizes awarded to the winning team.");
    }

    private void seedAboutIfMissing(String aliasName, String about) {
        eventRepository.findByAliasName(aliasName).ifPresent(event -> {
            if (event.getAbout() == null || event.getAbout().isBlank()) {
                event.setAbout(about);
                eventRepository.save(event);
                logger.info("Seeded about for event @{}", aliasName);
            }
        });
    }

    private void seedTagsIfEmpty(String aliasName, List<String> tags) {
        eventRepository.findByAliasName(aliasName).ifPresent(event -> {
            if (event.getTags() == null || event.getTags().isEmpty()) {
                event.setTags(tags);
                eventRepository.save(event);
                logger.info("Seeded tags for event @{}", aliasName);
            }
        });
    }

    // =========================================================================
    // Uri Levine — investor showcase scenario
    // =========================================================================

    /**
     * Creates a realistic use-case for Uri Levine as a Wheres power user:
     * - "Startup Week with Uri Levine" parent event (MODERATED) with 3 child events
     * - Standalone online Q&A
     * Designed to demo the full feature set: parent/child hierarchy, places, schedules, PRESENTIAL + ONLINE.
     */
    private int createUriLevineEvents(LocalDateTime now) {
        Account uriAccount = accountRepository.findByUsername("uri@levine.vc").orElse(null);
        if (uriAccount == null) {
            logger.warn("Uri Levine account not found — skipping investor showcase events.");
            return 0;
        }
        assignEventOrganizerRole(uriAccount);

        Place garageVC      = placeRepository.findByAliasName("garagevcnyc").orElse(null);
        Place techStartHub  = placeRepository.findByAliasName("techstarthubnyc").orElse(null);

        com.wheres.api.country.domain.entity.Country usa =
                countryRepository.findByCountryCode("USA").orElse(null);
        com.wheres.api.region.domain.entity.Region newYork = usa != null
                ? regionRepository.findByRegionCodeAndCountry("US-NY", usa).orElse(null)
                : null;

        final String WEEK_ALIAS = "uristartupweek";
        int created = 0;

        // ── Child 1: Keynote — "Fall in Love with the Problem" — Day +15, TechStart Hub
        LocalDateTime k1Start = now.plusDays(15).withHour(10).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime k1End   = now.plusDays(15).withHour(12).withMinute(30).withSecond(0).withNano(0);
        Event keynote = null;
        if (techStartHub != null) {
            keynote = createChildEventAtPlace(
                    "fallinlovekeynote",
                    "Keynote: Fall in Love with the Problem",
                    "Uri Levine shares the philosophy behind Waze: forget the solution, obsess over the problem. A talk that reframes how entrepreneurs think.",
                    uriAccount, techStartHub, EventType.PRESENTIAL, EventStatus.PUBLISHED,
                    k1Start, k1End, 400, WEEK_ALIAS);
            if (keynote != null) {
                created++;
                addScheduleIfEmpty(keynote, List.of(
                        buildItem("The Waze Origin Story",
                                "How a traffic jam in Tel Aviv became a $1.1B acquisition",
                                k1Start, k1Start.plusMinutes(30), 0,
                                List.of(participant("urilevine", "Uri Levine"))),
                        buildItem("Fall in Love with the Problem",
                                "The core framework: define the pain, validate the market, build the minimum",
                                k1Start.plusMinutes(30), k1Start.plusHours(1).plusMinutes(15), 1,
                                List.of(participant("urilevine", "Uri Levine"))),
                        buildItem("Q&A",
                                "Open questions from the audience",
                                k1Start.plusHours(1).plusMinutes(15), k1End, 2,
                                List.of(participant("urilevine", "Uri Levine")))
                ));
            }
        }

        // ── Child 2: "Lessons from Building Waze" — Day +16, Garage VC
        LocalDateTime k2Start = now.plusDays(16).withHour(14).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime k2End   = now.plusDays(16).withHour(17).withMinute(0).withSecond(0).withNano(0);
        Event wazeSession = null;
        if (garageVC != null) {
            wazeSession = createChildEventAtPlace(
                    "wazelessonslive",
                    "Lessons from Building Waze",
                    "A deep-dive at Garage VC on what it takes to build a product used by 700 million people. From zero users to Google HQ — unfiltered.",
                    uriAccount, garageVC, EventType.PRESENTIAL, EventStatus.PUBLISHED,
                    k2Start, k2End, 60, WEEK_ALIAS);
            if (wazeSession != null) {
                created++;
                addScheduleIfEmpty(wazeSession, List.of(
                        buildItem("From Idea to First User",
                                "The MVP mindset — ship fast, learn faster",
                                k2Start, k2Start.plusMinutes(45), 0,
                                List.of(participant("urilevine", "Uri Levine"))),
                        buildItem("Growing Without a Map",
                                "Scaling a two-sided marketplace with zero marketing budget",
                                k2Start.plusMinutes(45), k2Start.plusHours(1).plusMinutes(30), 1,
                                List.of(participant("urilevine", "Uri Levine"))),
                        buildItem("The $1.1B Acquisition",
                                "What Google bought — and what that process really looked like from the inside",
                                k2Start.plusHours(1).plusMinutes(30), k2Start.plusHours(2).plusMinutes(15), 2,
                                List.of(participant("urilevine", "Uri Levine"))),
                        buildItem("What I Would Do Differently",
                                "Honest reflection on mistakes, missed turns and better routes",
                                k2Start.plusHours(2).plusMinutes(15), k2End, 3,
                                List.of(participant("urilevine", "Uri Levine")))
                ));
            }
        }

        // ── Child 3: "Pitch Night — Impress the Investor" — Day +17, TechStart Hub
        LocalDateTime k3Start = now.plusDays(17).withHour(18).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime k3End   = now.plusDays(17).withHour(22).withMinute(0).withSecond(0).withNano(0);
        Event pitchNight = null;
        if (techStartHub != null) {
            pitchNight = createChildEventAtPlace(
                    "pitchnighturi",
                    "Pitch Night: Impress the Investor",
                    "Ten startups. Five minutes each. One investor who has seen it all. Uri Levine gives live feedback — the good, the brutal and the fixable.",
                    uriAccount, techStartHub, EventType.PRESENTIAL, EventStatus.PUBLISHED,
                    k3Start, k3End, 200, WEEK_ALIAS);
            if (pitchNight != null) {
                created++;
                addScheduleIfEmpty(pitchNight, List.of(
                        buildItem("What Uri Looks For in a Startup",
                                "A 30-minute primer before the pitches begin",
                                k3Start, k3Start.plusMinutes(30), 0,
                                List.of(participant("urilevine", "Uri Levine"))),
                        buildItem("Startup Pitches — Batch 1",
                                "Five startups, five minutes each. Judges score in real time.",
                                k3Start.plusMinutes(30), k3Start.plusHours(1).plusMinutes(30), 1,
                                List.of(participant("urilevine", "Uri Levine"),
                                        participant(null, "Panel of Judges"))),
                        buildItem("Startup Pitches — Batch 2",
                                "Five more startups battle for the top spot",
                                k3Start.plusHours(1).plusMinutes(30), k3Start.plusHours(2).plusMinutes(30), 2,
                                List.of(participant("urilevine", "Uri Levine"),
                                        participant(null, "Panel of Judges"))),
                        buildItem("Live Feedback & Winner Announcement",
                                "Uri gives detailed feedback on each pitch and announces the winner",
                                k3Start.plusHours(2).plusMinutes(30), k3Start.plusHours(3), 3,
                                List.of(participant("urilevine", "Uri Levine"))),
                        buildItem("Networking & Drinks",
                                "Founders, investors and builders mingle",
                                k3Start.plusHours(3), k3End, 4,
                                List.of())
                ));
            }
        }

        // ── Parent event: "Startup Week with Uri Levine" (MODERATED) — Day +15 to +17
        if (usa != null && newYork != null) {
            LocalDateTime weekStart = now.plusDays(15).withHour(0).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime weekEnd   = now.plusDays(17).withHour(23).withMinute(59).withSecond(0).withNano(0);
            Event startupWeek = createParentEvent(
                    WEEK_ALIAS,
                    "Startup Week with Uri Levine",
                    "Three days, three events, one city. Uri Levine — co-founder of Waze — opens his playbook for founders ready to fall in love with their problem.",
                    uriAccount, usa, newYork,
                    "Flatiron District, New York, NY, USA",
                    new java.math.BigDecimal("40.7410"), new java.math.BigDecimal("-73.9897"),
                    EventType.PRESENTIAL, EventStatus.PUBLISHED,
                    weekStart, weekEnd, null, VinculationMode.MODERATED);
            if (startupWeek != null) {
                created++;
                addScheduleIfEmpty(startupWeek, List.of(
                        buildLinkedItem(
                                "Keynote: Fall in Love with the Problem",
                                "Uri's signature talk — the philosophy behind Waze and every great startup",
                                k1Start, k1End, 0,
                                "fallinlovekeynote", "TechStart Hub NYC, 902 Broadway"),
                        buildLinkedItem(
                                "Lessons from Building Waze",
                                "Deep-dive session at Garage VC — from MVP to Google acquisition",
                                k2Start, k2End, 1,
                                "wazelessonslive", "Garage VC, 85 5th Ave"),
                        buildLinkedItem(
                                "Pitch Night: Impress the Investor",
                                "Ten startups pitch live. Uri gives real-time feedback and picks a winner.",
                                k3Start, k3End, 2,
                                "pitchnighturi", "TechStart Hub NYC, 902 Broadway")
                ));
            }
        }

        // ── Standalone: "Ask the Entrepreneur" — online Q&A — Day +10
        {
            LocalDateTime qaStart = now.plusDays(10).withHour(19).withMinute(0).withSecond(0).withNano(0);
            Event onlineQa = createOnlineEvent(
                    "urilevineqa",
                    "Ask the Entrepreneur: Uri Levine Live Q&A",
                    "Submit questions in advance or ask live. Uri Levine answers everything — fundraising, product strategy, co-founder dynamics and exits.",
                    uriAccount, EventType.ONLINE, EventStatus.PUBLISHED,
                    qaStart, now.plusDays(10).withHour(21).withMinute(0).withSecond(0).withNano(0), null);
            if (onlineQa != null) {
                created++;
                addScheduleIfEmpty(onlineQa, List.of(
                        buildItem("Context: What Uri Is Working On Now",
                                "A brief update on current investments and the problems he's obsessing over",
                                qaStart, qaStart.plusMinutes(20), 0,
                                List.of(participant("urilevine", "Uri Levine"))),
                        buildItem("On Startups & Problem-Solving",
                                "How to validate a problem, find early adopters and know when to pivot",
                                qaStart.plusMinutes(20), qaStart.plusHours(1), 1,
                                List.of(participant("urilevine", "Uri Levine"))),
                        buildItem("Open Q&A",
                                "Anything goes — fundraising, scaling, hiring, exits",
                                qaStart.plusHours(1), qaStart.plusHours(2), 2,
                                List.of(participant("urilevine", "Uri Levine")))
                ));
            }
        }

        return created;
    }

    // =========================================================================
    // Greenwich Village — Folk Revival + Beat Generation scenario
    // =========================================================================

    private int createGreenwichVillageEvents(Account fred, Account velma, Account shaggy,
                                              Country usa, Region california, LocalDateTime now) {
        // Load Greenwich Village accounts
        com.wheres.api.account.domain.entity.Account dylanAccount =
                accountRepository.findByUsername("bobdylan@greenwich.com").orElse(null);
        com.wheres.api.account.domain.entity.Account kerouacAccount =
                accountRepository.findByUsername("jackkerouac@greenwich.com").orElse(null);
        com.wheres.api.account.domain.entity.Account ginsbergAccount =
                accountRepository.findByUsername("allenginsberg@greenwich.com").orElse(null);
        com.wheres.api.account.domain.entity.Account baezAccount =
                accountRepository.findByUsername("joanbaez@greenwich.com").orElse(null);
        com.wheres.api.account.domain.entity.Account vanRonkAccount =
                accountRepository.findByUsername("davevanronk@greenwich.com").orElse(null);

        if (dylanAccount == null || kerouacAccount == null || ginsbergAccount == null
                || baezAccount == null || vanRonkAccount == null) {
            logger.warn("Greenwich Village accounts not found — skipping events.");
            return 0;
        }

        assignEventOrganizerRole(dylanAccount);
        assignEventOrganizerRole(kerouacAccount);
        assignEventOrganizerRole(ginsbergAccount);
        assignEventOrganizerRole(baezAccount);
        assignEventOrganizerRole(vanRonkAccount);

        // Load places
        Place cafeWha          = placeRepository.findByAliasName("cafewha").orElse(null);
        Place bitterEnd        = placeRepository.findByAliasName("bitterend").orElse(null);
        Place washingtonSquare = placeRepository.findByAliasName("washingtonsquarepark").orElse(null);
        Place villageVanguard  = placeRepository.findByAliasName("villagevanguard").orElse(null);

        final String FOLK_REVIVAL_ALIAS = "folkrevival";
        int created = 0;

        // ── Child events (under the Folk Revival parent) ──────────────────────

        // Child 1: Folk Night at Cafe Wha? — Bob Dylan acoustic set — Day +8
        LocalDateTime ev1Start = now.plusDays(8).withHour(21).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime ev1End   = now.plusDays(8).withHour(23).withMinute(30).withSecond(0).withNano(0);
        Event folkNight = null;
        if (cafeWha != null) {
            folkNight = createChildEventAtPlace(
                    "folknightcafewha",
                    "Folk Night at Cafe Wha?",
                    "An intimate acoustic evening hosted by Bob Dylan. Original songs, blues covers and stories from the road. " +
                    "Limited to 120 seats — arrive early.",
                    dylanAccount, cafeWha, EventType.PRESENTIAL, EventStatus.PUBLISHED,
                    ev1Start, ev1End, 120, FOLK_REVIVAL_ALIAS);
            if (folkNight != null) {
                created++;
                addScheduleIfEmpty(folkNight, List.of(
                        buildItem("Doors Open & Warm-up Act", "Local folk duo opens the evening",
                                ev1Start, ev1Start.plusMinutes(45), 0,
                                List.of(participant(null, "Ramblin' Jack Elliott"))),
                        buildItem("Bob Dylan — Acoustic Set",
                                "Original compositions and interpretations of traditional folk and blues",
                                ev1Start.plusMinutes(45), ev1Start.plusHours(2), 1,
                                List.of(participant("bobdylan", "Bob Dylan"))),
                        buildItem("Open Stage & Jam Session", "Anyone with something to share is welcome up",
                                ev1Start.plusHours(2), ev1End, 2,
                                List.of(participant("davevanronk", "Dave Van Ronk"),
                                        participant("bobdylan", "Bob Dylan")))
                ));
            }
        }

        // Child 2: Joan Baez: Live at Village Vanguard — Day +12
        LocalDateTime ev2Start = now.plusDays(12).withHour(20).withMinute(30).withSecond(0).withNano(0);
        LocalDateTime ev2End   = now.plusDays(12).withHour(23).withMinute(0).withSecond(0).withNano(0);
        Event vanguardShow = null;
        if (villageVanguard != null) {
            vanguardShow = createChildEventAtPlace(
                    "joanbaezlivevanguard",
                    "Joan Baez: Live at Village Vanguard",
                    "An intimate Joan Baez concert at the Village Vanguard. Folk ballads, protest songs and her three-octave voice in the most storied jazz basement.",
                    baezAccount, villageVanguard, EventType.PRESENTIAL, EventStatus.PUBLISHED,
                    ev2Start, ev2End, 150, FOLK_REVIVAL_ALIAS);
            if (vanguardShow != null) {
                created++;
                addScheduleIfEmpty(vanguardShow, List.of(
                        buildItem("First Set", "Traditional ballads and original compositions",
                                ev2Start, ev2Start.plusHours(1).plusMinutes(15), 0,
                                List.of(participant("joanbaez", "Joan Baez"))),
                        buildItem("Intermission", null,
                                ev2Start.plusHours(1).plusMinutes(15), ev2Start.plusHours(1).plusMinutes(30), 1,
                                List.of()),
                        buildItem("Second Set", "Protest songs, civil rights anthems and a surprise duet",
                                ev2Start.plusHours(1).plusMinutes(30), ev2End, 2,
                                List.of(participant("joanbaez", "Joan Baez"),
                                        participant("bobdylan", "Bob Dylan")))
                ));
            }
        }

        // Child 3: Washington Square Folk Festival — Day +18
        LocalDateTime ev3Start = now.plusDays(18).withHour(13).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime ev3End   = now.plusDays(18).withHour(20).withMinute(0).withSecond(0).withNano(0);
        Event folkFest = null;
        if (washingtonSquare != null) {
            folkFest = createChildEventAtPlace(
                    "washingtonsqfolkfest",
                    "Washington Square Folk Festival",
                    "Free outdoor folk festival in Greenwich Village. Multiple stages, instrument workshops and communal singing around the fountain. All welcome.",
                    vanRonkAccount, washingtonSquare, EventType.PRESENTIAL, EventStatus.PUBLISHED,
                    ev3Start, ev3End, 3000, FOLK_REVIVAL_ALIAS);
            if (folkFest != null) {
                created++;
                addScheduleIfEmpty(folkFest, List.of(
                        buildItem("Opening Sing-Along", "Everyone welcome — bring your guitar",
                                ev3Start, ev3Start.plusHours(1), 0,
                                List.of(participant("davevanronk", "Dave Van Ronk"))),
                        buildItem("Acoustic Stage — Joan Baez", "An unforgettable afternoon set under the arch",
                                ev3Start.plusHours(1), ev3Start.plusHours(2).plusMinutes(30), 1,
                                List.of(participant("joanbaez", "Joan Baez"))),
                        buildItem("Acoustic Stage — Bob Dylan", "New songs from a rising voice of the Village",
                                ev3Start.plusHours(2).plusMinutes(30), ev3Start.plusHours(4), 2,
                                List.of(participant("bobdylan", "Bob Dylan"))),
                        buildItem("Closing Jam — All Artists", "Communal finale around the fountain",
                                ev3Start.plusHours(4), ev3End, 3,
                                List.of(participant("davevanronk", "Dave Van Ronk"),
                                        participant("joanbaez", "Joan Baez"),
                                        participant("bobdylan", "Bob Dylan")))
                ));
            }
        }

        // ── Parent event (MODERATED) ───────────────────────────────────────────
        com.wheres.api.country.domain.entity.Country nyCountry =
                countryRepository.findByCountryCode("USA").orElse(null);
        com.wheres.api.region.domain.entity.Region nyRegion = nyCountry != null
                ? regionRepository.findByRegionCodeAndCountry("US-NY", nyCountry).orElse(null)
                : null;

        if (nyCountry != null && nyRegion != null) {
            LocalDateTime revivalStart = now.plusDays(8).withHour(0).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime revivalEnd   = now.plusDays(18).withHour(23).withMinute(59).withSecond(0).withNano(0);
            Event folkRevival = createParentEvent(
                    FOLK_REVIVAL_ALIAS,
                    "Greenwich Village Folk Revival",
                    "Ten days celebrating the music, poetry and spirit that defined Greenwich Village in its golden era. Three venues, dozens of artists.",
                    vanRonkAccount, nyCountry, nyRegion,
                    "Greenwich Village, New York, NY, USA",
                    new java.math.BigDecimal("40.7308"), new java.math.BigDecimal("-74.0023"),
                    EventType.PRESENTIAL, EventStatus.PUBLISHED,
                    revivalStart, revivalEnd, null, VinculationMode.MODERATED);
            if (folkRevival != null) {
                created++;
                addScheduleIfEmpty(folkRevival, List.of(
                        buildLinkedItem("Folk Night at Cafe Wha?",
                                "Bob Dylan opens the festival with an intimate acoustic set on MacDougal Street",
                                ev1Start, ev1End, 0,
                                "folknightcafewha", "Cafe Wha?, 115 MacDougal St"),
                        buildLinkedItem("Joan Baez: Live at Village Vanguard",
                                "A mesmerizing solo concert at the world's most storied jazz basement",
                                ev2Start, ev2End, 1,
                                "joanbaezlivevanguard", "Village Vanguard, 178 7th Ave S"),
                        buildLinkedItem("Washington Square Folk Festival",
                                "Free outdoor festival with multiple stages and communal sing-alongs",
                                ev3Start, ev3End, 2,
                                "washingtonsqfolkfest", "Washington Square Park"),
                        buildItemWithLocation("Festival After-Party",
                                "Join the musicians for an informal night at the most legendary tavern in the Village",
                                ev3End, ev3End.plusHours(3), 3,
                                "White Horse Tavern, 567 Hudson St",
                                List.of(participant("davevanronk", "Dave Van Ronk"),
                                        participant("bobdylan", "Bob Dylan"),
                                        participant("joanbaez", "Joan Baez")))
                ));
            }
        }

        // ── Standalone events ──────────────────────────────────────────────────

        // Howl: A Night of Beat Poetry — Allen Ginsberg at The Bitter End — Day +9
        if (bitterEnd != null) {
            LocalDateTime ev4Start = now.plusDays(9).withHour(20).withMinute(0).withSecond(0).withNano(0);
            Event howl = createEventAtPlace(
                    "howlbeatpoetry",
                    "Howl: A Night of Beat Poetry",
                    "Allen Ginsberg and fellow Beat writers recite their most powerful works. " +
                    "Free verse, jazz undertones and an electric atmosphere on Bleecker Street.",
                    ginsbergAccount, bitterEnd, EventType.PRESENTIAL, EventStatus.PUBLISHED,
                    ev4Start, now.plusDays(9).withHour(22).withMinute(30).withSecond(0).withNano(0), 80);
            if (howl != null) {
                created++;
                addScheduleIfEmpty(howl, List.of(
                        buildItem("Introduction to Beat Literature",
                                "A brief history of the movement and the writers who defined it",
                                ev4Start, ev4Start.plusMinutes(20), 0,
                                List.of(participant("jackkerouac", "Jack Kerouac"))),
                        buildItem("Reading: Howl (Parts I & II)",
                                "Allen Ginsberg performs his landmark poem in full",
                                ev4Start.plusMinutes(20), ev4Start.plusHours(1), 1,
                                List.of(participant("allenginsberg", "Allen Ginsberg"))),
                        buildItem("Excerpts from On The Road",
                                "Jack Kerouac reads selected passages from his seminal novel",
                                ev4Start.plusHours(1), ev4Start.plusHours(1).plusMinutes(40), 2,
                                List.of(participant("jackkerouac", "Jack Kerouac"))),
                        buildItem("Open Mic — Beat Poetry", "Audience members share original work",
                                ev4Start.plusHours(1).plusMinutes(40), ev4Start.plusHours(2).plusMinutes(30), 3,
                                List.of(participant("allenginsberg", "Allen Ginsberg")))
                ));
            }
        }

        // The Beat Literary Circle — online — Jack Kerouac — Day +7
        {
            LocalDateTime ev5Start = now.plusDays(7).withHour(19).withMinute(0).withSecond(0).withNano(0);
            Event beatCircle = createOnlineEvent(
                    "beatliterarycircle",
                    "The Beat Literary Circle",
                    "A virtual gathering to discuss the works of Kerouac, Ginsberg and Burroughs. Come with your thoughts and a dog-eared copy of something important.",
                    kerouacAccount, EventType.ONLINE, EventStatus.PUBLISHED,
                    ev5Start, now.plusDays(7).withHour(21).withMinute(0).withSecond(0).withNano(0), null);
            if (beatCircle != null) {
                created++;
                addScheduleIfEmpty(beatCircle, List.of(
                        buildItem("What Is Beat?",
                                "Opening discussion on the philosophy and ethos behind the movement",
                                ev5Start, ev5Start.plusMinutes(30), 0,
                                List.of(participant("jackkerouac", "Jack Kerouac"),
                                        participant("allenginsberg", "Allen Ginsberg"))),
                        buildItem("Reading & Analysis: On The Road",
                                "Selected passages with commentary and context",
                                ev5Start.plusMinutes(30), ev5Start.plusHours(1), 1,
                                List.of(participant("jackkerouac", "Jack Kerouac"))),
                        buildItem("Open Discussion", "Your questions, interpretations and recommended reads",
                                ev5Start.plusHours(1), ev5Start.plusHours(2), 2,
                                List.of(participant("allenginsberg", "Allen Ginsberg"),
                                        participant("jackkerouac", "Jack Kerouac")))
                ));
            }
        }

        return created;
    }

    /** Creates a child event linked to an existing {@link Place}. */
    private Event createChildEventAtPlace(String aliasName, String name, String description,
            com.wheres.api.account.domain.entity.Account owner, Place place,
            EventType eventType, EventStatus status,
            LocalDateTime startDate, LocalDateTime endDate, Integer capacity, String parentAliasName) {
        var existingOpt = eventRepository.findByAliasName(aliasName);
        if (existingOpt.isPresent()) {
            var existing = existingOpt.get();
            try {
                var profile = existing.getProfile();
                if (profile != null && (profile.getPhotoUrl() == null || profile.getPhotoUrl().isBlank())) {
                    java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("events", aliasName, existing.getId(), "profile-photos");
                    if (!photos.isEmpty()) {
                        existing.getProfile().setPhotoUrl(photos.get(0));
                        eventRepository.save(existing);
                        logger.info("Attached seeded photo to existing child event {}", aliasName);
                    }
                }
            } catch (Exception e) {
                logger.warn("Failed to attach seeded photo for existing child event {}: {}", aliasName, e.getMessage());
            }
            return null;
        }
        Alias alias = Alias.builder().aliasName(aliasName).aliasType(AliasType.EVENT).build();
        Profile profile = new Profile();
        profile.setName(name);
        profile.setDescription(description);
        Alias ownerAliasObj = determineOwnerAlias(owner, place);
        Event event = Event.builder()
                .alias(alias).profile(profile)
                .ownerAccountId(owner.getId())
                .ownerAlias(ownerAliasObj)
                .place(place)
                .eventType(eventType).status(status)
                .startDate(startDate).endDate(endDate)
                .capacity(capacity)
                .parentAliasName(parentAliasName)
                .parentApproved(true)
                .build();
        Event saved = eventRepository.save(event);
        java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("events", aliasName, saved.getId(), "profile-photos");
        if (!photos.isEmpty()) {
            saved.getProfile().setPhotoUrl(photos.get(0));
            saved = eventRepository.save(saved);
        }
        logger.info("Created child event: @{} → parent @{} (photos={})", aliasName, parentAliasName, photos.size());
        return saved;
    }

    private Event createEventAtPlace(String aliasName, String name, String description,
                                    Account owner, Place place, EventType eventType,
                                    EventStatus status, LocalDateTime startDate,
                                    LocalDateTime endDate, Integer capacity) {
        var existingOpt = eventRepository.findByAliasName(aliasName);
        if (existingOpt.isPresent()) {
            var existing = existingOpt.get();
            try {
                var profile = existing.getProfile();
                if (profile != null && (profile.getPhotoUrl() == null || profile.getPhotoUrl().isBlank())) {
                    java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("events", aliasName, existing.getId(), "profile-photos");
                    if (!photos.isEmpty()) {
                        existing.getProfile().setPhotoUrl(photos.get(0));
                        eventRepository.save(existing);
                        logger.info("Attached seeded photo to existing event {}", aliasName);
                    }
                }
            } catch (Exception e) {
                logger.warn("Failed to attach seeded photo for existing event {}: {}", aliasName, e.getMessage());
            }
            return null;
        }
        Alias alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.EVENT)
                .build();

        Profile profile = new Profile();
        profile.setName(name);
        profile.setDescription(description);

        Alias ownerAliasObj = determineOwnerAlias(owner, place);

        Event event = Event.builder()
                .alias(alias)
                .profile(profile)
                .ownerAccountId(owner.getId())
                .ownerAlias(ownerAliasObj)
                .place(place)
                .eventType(eventType)
                .status(status)
                .startDate(startDate)
                .endDate(endDate)
                .capacity(capacity)
                .build();

        Event saved = eventRepository.save(event);
        java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("events", aliasName, saved.getId(), "profile-photos");
        if (!photos.isEmpty()) {
            saved.getProfile().setPhotoUrl(photos.get(0));
            saved = eventRepository.save(saved);
        }
        logger.info("Created test event: {} with alias @{} at place @{} (photos={})", name, aliasName,
                place.getAliasName(), photos.size());
        return saved;
    }

    private Event createOnlineEvent(String aliasName, String name, String description,
                                   Account owner, EventType eventType, EventStatus status,
                                   LocalDateTime startDate, LocalDateTime endDate, Integer capacity) {
        var existingOpt = eventRepository.findByAliasName(aliasName);
        if (existingOpt.isPresent()) {
            var existing = existingOpt.get();
            try {
                var profile = existing.getProfile();
                if (profile != null && (profile.getPhotoUrl() == null || profile.getPhotoUrl().isBlank())) {
                    java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("events", aliasName, existing.getId(), "profile-photos");
                    if (!photos.isEmpty()) {
                        existing.getProfile().setPhotoUrl(photos.get(0));
                        eventRepository.save(existing);
                        logger.info("Attached seeded photo to existing online event {}", aliasName);
                    }
                }
            } catch (Exception e) {
                logger.warn("Failed to attach seeded photo for existing online event {}: {}", aliasName, e.getMessage());
            }
            return null;
        }
        Alias alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.EVENT)
                .build();

        Profile profile = new Profile();
        profile.setName(name);
        profile.setDescription(description);

        Alias ownerAliasObj = determineOwnerAlias(owner, null);

        Event event = Event.builder()
                .alias(alias)
                .profile(profile)
                .ownerAccountId(owner.getId())
                .ownerAlias(ownerAliasObj)
                .eventType(eventType)
                .status(status)
                .startDate(startDate)
                .endDate(endDate)
                .capacity(capacity)
                .build();

        Event saved = eventRepository.save(event);
        java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("events", aliasName, saved.getId(), "profile-photos");
        if (!photos.isEmpty()) {
            saved.getProfile().setPhotoUrl(photos.get(0));
            saved = eventRepository.save(saved);
        }
        logger.info("Created test event: {} with alias @{} (online) (photos={})", name, aliasName, photos.size());
        return saved;
    }

    private Event createEventWithAddress(String aliasName, String name, String description,
                                        Account owner, Country country, Region region,
                                        String formattedAddress, EventType eventType,
                                        EventStatus status, LocalDateTime startDate,
                                        LocalDateTime endDate, Integer capacity) {
        var existingOpt = eventRepository.findByAliasName(aliasName);
        if (existingOpt.isPresent()) {
            var existing = existingOpt.get();
            try {
                var profile = existing.getProfile();
                if (profile != null && (profile.getPhotoUrl() == null || profile.getPhotoUrl().isBlank())) {
                    java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("events", aliasName, existing.getId(), "profile-photos");
                    if (!photos.isEmpty()) {
                        existing.getProfile().setPhotoUrl(photos.get(0));
                        eventRepository.save(existing);
                        logger.info("Attached seeded photo to existing event with address {}", aliasName);
                    }
                }
            } catch (Exception e) {
                logger.warn("Failed to attach seeded photo for existing event with address {}: {}", aliasName, e.getMessage());
            }
            return null;
        }
        Alias alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.EVENT)
                .build();

        Profile profile = new Profile();
        profile.setName(name);
        profile.setDescription(description);

        Alias ownerAliasObj = determineOwnerAlias(owner, null);

        Address address = Address.builder()
                .country(country)
                .region(region)
                .formattedAddress(formattedAddress)
                .latitude(CRYSTAL_COVE_LAT.add(new BigDecimal("0.005")))
                .longitude(CRYSTAL_COVE_LNG.subtract(new BigDecimal("0.003")))
                .build();
        Address savedAddress = addressRepository.save(address);

        Event event = Event.builder()
                .alias(alias)
                .profile(profile)
                .ownerAccountId(owner.getId())
                .ownerAlias(ownerAliasObj)
                .address(savedAddress)
                .eventType(eventType)
                .status(status)
                .startDate(startDate)
                .endDate(endDate)
                .capacity(capacity)
                .build();

        Event saved = eventRepository.save(event);
        java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("events", aliasName, saved.getId(), "profile-photos");
        if (!photos.isEmpty()) {
            saved.getProfile().setPhotoUrl(photos.get(0));
            saved = eventRepository.save(saved);
        }
        logger.info("Created test event: {} with alias @{} at {} (photos={})", name, aliasName, formattedAddress, photos.size());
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

        /**
         * Resolves a reasonable owner alias for seeded events.
         * Preference order:
         *  - If a Place is provided and is owned by the account, use the Place alias
         *  - Otherwise, use the Person alias for the account (if present)
         */
        private Alias determineOwnerAlias(Account owner, Place place) {
                // Follow the same approach as DevProductInitializer: prefer the Person alias
                try {
                        return personRepository.findByAccountId(owner.getId()).map(Person::getAlias).orElse(null);
                } catch (Exception e) {
                        logger.warn("Failed to determine ownerAlias for account {}: {}", owner.getId(), e.getMessage());
                        return null;
                }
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
        var existingOpt = eventRepository.findByAliasName(aliasName);
        if (existingOpt.isPresent()) {
            var existing = existingOpt.get();
            try {
                var profile = existing.getProfile();
                if (profile != null && (profile.getPhotoUrl() == null || profile.getPhotoUrl().isBlank())) {
                    java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("events", aliasName, existing.getId(), "profile-photos");
                    if (!photos.isEmpty()) {
                        existing.getProfile().setPhotoUrl(photos.get(0));
                        eventRepository.save(existing);
                        logger.info("Attached seeded photo to existing child event {}", aliasName);
                    }
                }
            } catch (Exception e) {
                logger.warn("Failed to attach seeded photo for existing child event {}: {}", aliasName, e.getMessage());
            }
            return null;
        }
        Alias alias = Alias.builder().aliasName(aliasName).aliasType(AliasType.EVENT).build();
        Profile profile = new Profile();
        profile.setName(name);
        profile.setDescription(description);

        Alias ownerAliasObj = determineOwnerAlias(owner, null);

        Address address = Address.builder()
                .country(country).region(region)
                .formattedAddress(formattedAddress)
                .latitude(lat).longitude(lng)
                .build();
        Address savedAddress = addressRepository.save(address);

        Event event = Event.builder()
                .alias(alias).profile(profile)
                .ownerAccountId(owner.getId())
                .ownerAlias(ownerAliasObj)
                .address(savedAddress)
                .eventType(eventType).status(status)
                .startDate(startDate).endDate(endDate)
                .capacity(capacity)
                .parentAliasName(parentAliasName)
                .parentApproved(true)
                .build();

        Event saved = eventRepository.save(event);
        java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("events", aliasName, saved.getId(), "profile-photos");
        if (!photos.isEmpty()) {
            saved.getProfile().setPhotoUrl(photos.get(0));
            saved = eventRepository.save(saved);
        }
        logger.info("Created child event: @{} → parent @{} (photos={})", aliasName, parentAliasName, photos.size());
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
        var existingOpt = eventRepository.findByAliasName(aliasName);
        if (existingOpt.isPresent()) {
            var existing = existingOpt.get();
            try {
                var profile = existing.getProfile();
                if (profile != null && (profile.getPhotoUrl() == null || profile.getPhotoUrl().isBlank())) {
                    java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("events", aliasName, existing.getId(), "profile-photos");
                    if (!photos.isEmpty()) {
                        existing.getProfile().setPhotoUrl(photos.get(0));
                        eventRepository.save(existing);
                        logger.info("Attached seeded photo to existing parent event {}", aliasName);
                    }
                }
            } catch (Exception e) {
                logger.warn("Failed to attach seeded photo for existing parent event {}: {}", aliasName, e.getMessage());
            }
            return null;
        }
        Alias alias = Alias.builder().aliasName(aliasName).aliasType(AliasType.EVENT).build();
        Profile profile = new Profile();
        profile.setName(name);
        profile.setDescription(description);

        Alias ownerAliasObj = determineOwnerAlias(owner, null);

        Address address = Address.builder()
                .country(country).region(region)
                .formattedAddress(formattedAddress)
                .latitude(lat).longitude(lng)
                .build();
        Address savedAddress = addressRepository.save(address);

        Event event = Event.builder()
                .alias(alias).profile(profile)
                .ownerAccountId(owner.getId())
                .ownerAlias(ownerAliasObj)
                .address(savedAddress)
                .eventType(eventType).status(status)
                .startDate(startDate).endDate(endDate)
                .capacity(capacity)
                .vinculationMode(vinculationMode)
                .build();

        Event saved = eventRepository.save(event);
        java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("events", aliasName, saved.getId(), "profile-photos");
        if (!photos.isEmpty()) {
            saved.getProfile().setPhotoUrl(photos.get(0));
            saved = eventRepository.save(saved);
        }
        logger.info("Created parent event: @{} [{}] (photos={})", aliasName, vinculationMode, photos.size());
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

    // =========================================================================
    // Spider-Man / Avengers — temporal variety showcase
    // =========================================================================

    /**
     * Creates Marvel-themed events with intentional temporal variety:
     * <ul>
     *   <li><b>Always happening now</b> — starts 2 hours ago, ends 4 hours from now</li>
     *   <li><b>Already happened</b> — yesterday</li>
     *   <li><b>Happening tomorrow</b> — starts tomorrow morning</li>
     *   <li>One online event + one at a place</li>
     * </ul>
     */
    private int createMarvelEvents(LocalDateTime now) {
        Account peterAccount   = accountRepository.findByUsername("peter@dailybugle.com").orElse(null);
        Account tonyAccount    = accountRepository.findByUsername("tony@starkindustries.com").orElse(null);
        Account steveAccount   = accountRepository.findByUsername("steve@avengers.org").orElse(null);
        Account natashaAccount = accountRepository.findByUsername("natasha@avengers.org").orElse(null);

        if (peterAccount == null || tonyAccount == null || steveAccount == null || natashaAccount == null) {
            logger.warn("Marvel accounts not found — skipping Marvel events.");
            return 0;
        }

        assignEventOrganizerRole(peterAccount);
        assignEventOrganizerRole(tonyAccount);
        assignEventOrganizerRole(steveAccount);
        assignEventOrganizerRole(natashaAccount);

        Place starkTower     = placeRepository.findByAliasName("starktower").orElse(null);
        Place dailyBugle     = placeRepository.findByAliasName("dailybugle").orElse(null);
        Place compound       = placeRepository.findByAliasName("avengerscompound").orElse(null);
        Place midtownSchool  = placeRepository.findByAliasName("midtownschooloftech").orElse(null);

        Country usa = countryRepository.findByCountryCode("USA").orElse(null);
        Region newYork = usa != null
                ? regionRepository.findByRegionCodeAndCountry("US-NY", usa).orElse(null)
                : null;

        int created = 0;

        // ── 1. ALWAYS HAPPENING NOW ──────────────────────────────────────────
        // Starts 2 h ago, ends 4 h from now → guaranteed to be "happening now" on every boot
        if (starkTower != null) {
            LocalDateTime hapStart = now.minusHours(2);
            LocalDateTime hapEnd   = now.plusHours(4);
            Event starkExpo = createEventAtPlace(
                    "starkexpolive",
                    "Stark Expo — Innovation Showcase",
                    "Tony Stark opens Stark Tower for a live showcase of next-gen tech. Arc reactor demos, nanotech suits, and clean energy.",
                    tonyAccount, starkTower, EventType.PRESENTIAL, EventStatus.PUBLISHED,
                    hapStart, hapEnd, 500);
            if (starkExpo != null) {
                created++;
                addScheduleIfEmpty(starkExpo, List.of(
                        buildItem("Opening: The Next Decade of Stark Industries",
                                "Tony Stark keynote on AI-powered armor and sustainable energy",
                                hapStart, hapStart.plusHours(1), 0,
                                List.of(participant("tonystark", "Tony Stark"))),
                        buildItem("Nanotech Suit Demo",
                                "Live demonstration of the Mark L self-assembling nanotech suit",
                                hapStart.plusHours(1), hapStart.plusHours(2), 1,
                                List.of(participant("tonystark", "Tony Stark"),
                                        participant("peterparker", "Peter Parker"))),
                        buildItem("Clean Energy Expo Floor",
                                "Browse cutting-edge tech from Stark Industries labs",
                                hapStart.plusHours(2), hapStart.plusHours(4), 2,
                                List.of()),
                        buildItem("Q&A with the Avengers",
                                "Ask anything — armor specs, battle stories, shawarma recommendations",
                                hapStart.plusHours(4), hapEnd, 3,
                                List.of(participant("tonystark", "Tony Stark"),
                                        participant("steverogers", "Steve Rogers"),
                                        participant("peterparker", "Peter Parker")))
                ));
            }
        }

        // ── 2. ALREADY HAPPENED (yesterday) ─────────────────────────────────
        if (dailyBugle != null) {
            LocalDateTime pastStart = now.minusDays(1).withHour(14).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime pastEnd   = now.minusDays(1).withHour(17).withMinute(0).withSecond(0).withNano(0);
            Event spideyPresser = createEventAtPlace(
                    "spideyphotopresser",
                    "Spider-Man: Hero or Menace? — Press Conference",
                    "J. Jonah Jameson hosts a Daily Bugle press conference: is Spider-Man a hero or a menace? Peter Parker will not be there.",
                    peterAccount, dailyBugle, EventType.PRESENTIAL, EventStatus.PUBLISHED,
                    pastStart, pastEnd, 80);
            if (spideyPresser != null) {
                created++;
                addScheduleIfEmpty(spideyPresser, List.of(
                        buildItem("Jameson's Opening Statement",
                                "Why Spider-Man is a menace: the evidence",
                                pastStart, pastStart.plusMinutes(30), 0,
                                List.of(participant(null, "J. Jonah Jameson"))),
                        buildItem("Expert Panel Discussion",
                                "Journalists, scientists and one very nervous photographer weigh in",
                                pastStart.plusMinutes(30), pastStart.plusHours(2), 1,
                                List.of(participant("peterparker", "Peter Parker"),
                                        participant(null, "J. Jonah Jameson"),
                                        participant(null, "Betty Brant"))),
                        buildItem("Open Q&A",
                                "The public asks questions — things get heated",
                                pastStart.plusHours(2), pastEnd, 2,
                                List.of(participant(null, "J. Jonah Jameson")))
                ));
            }
        }

        // ── 3. HAPPENING TOMORROW ───────────────────────────────────────────
        if (compound != null) {
            LocalDateTime tmrwStart = now.plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime tmrwEnd   = now.plusDays(1).withHour(17).withMinute(0).withSecond(0).withNano(0);
            Event avengersTraining = createEventAtPlace(
                    "avengerstrainingday",
                    "Avengers Training Day — Open Recruitment",
                    "Captain America leads an all-day training session at the compound. Physical tests, strategy drills, and team sparring.",
                    steveAccount, compound, EventType.PRESENTIAL, EventStatus.PUBLISHED,
                    tmrwStart, tmrwEnd, 30);
            if (avengersTraining != null) {
                created++;
                addScheduleIfEmpty(avengersTraining, List.of(
                        buildItem("Morning PT — Endurance Run",
                                "On your left. 5-mile run around the compound perimeter.",
                                tmrwStart, tmrwStart.plusHours(1).plusMinutes(30), 0,
                                List.of(participant("steverogers", "Steve Rogers"))),
                        buildItem("Combat Drills",
                                "Hand-to-hand combat, shield throwing, and tactical formations",
                                tmrwStart.plusHours(2), tmrwStart.plusHours(4), 1,
                                List.of(participant("steverogers", "Steve Rogers"),
                                        participant("natasharomanoff", "Natasha Romanoff"))),
                        buildItem("Lunch Break",
                                "Shawarma provided by Stark Industries catering",
                                tmrwStart.plusHours(4), tmrwStart.plusHours(5), 2,
                                List.of()),
                        buildItem("Team Sparring Session",
                                "Full team exercises — simulated threat scenarios",
                                tmrwStart.plusHours(5), tmrwStart.plusHours(7), 3,
                                List.of(participant("steverogers", "Steve Rogers"),
                                        participant("natasharomanoff", "Natasha Romanoff"),
                                        participant("peterparker", "Peter Parker"))),
                        buildItem("Debrief & Assessment",
                                "Steve and Natasha review the day's performance",
                                tmrwStart.plusHours(7), tmrwEnd, 4,
                                List.of(participant("steverogers", "Steve Rogers"),
                                        participant("natasharomanoff", "Natasha Romanoff")))
                ));
            }
        }

        // ── 4. ONLINE — happening in 2 days ────────────────────────────────
        {
            LocalDateTime onlineStart = now.plusDays(2).withHour(20).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime onlineEnd   = now.plusDays(2).withHour(22).withMinute(0).withSecond(0).withNano(0);
            Event spideyOnline = createOnlineEvent(
                    "friendlyneighborhoodqa",
                    "Friendly Neighborhood Q&A — Spider-Man Live",
                    "Your friendly neighborhood Spider-Man answers fan questions. Topics: web-slinging physics, villain encounters, and school-life balance.",
                    peterAccount, EventType.ONLINE, EventStatus.PUBLISHED,
                    onlineStart, onlineEnd, null);
            if (spideyOnline != null) {
                created++;
                addScheduleIfEmpty(spideyOnline, List.of(
                        buildItem("Welcome & Mask Check",
                                "Making sure the camera angle hides my identity... I mean, setting up the stream",
                                onlineStart, onlineStart.plusMinutes(10), 0,
                                List.of(participant("peterparker", "Peter Parker"))),
                        buildItem("Fan Questions: Spider-Man Edition",
                                "Is web fluid organic or synthetic? How do you stick to walls? Boxers or briefs?",
                                onlineStart.plusMinutes(10), onlineStart.plusHours(1), 1,
                                List.of(participant("peterparker", "Peter Parker"),
                                        participant("nedleeds", "Ned Leeds"))),
                        buildItem("Special Guest: The Guy in the Chair",
                                "Ned Leeds joins to share what it's like being Spider-Man's tech support",
                                onlineStart.plusHours(1), onlineEnd, 2,
                                List.of(participant("peterparker", "Peter Parker"),
                                        participant("nedleeds", "Ned Leeds")))
                ));
            }
        }

        // ── 5. HAPPENING IN 3 DAYS — at Midtown School ──────────────────────
        if (midtownSchool != null) {
            LocalDateTime scienceStart = now.plusDays(3).withHour(10).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime scienceEnd   = now.plusDays(3).withHour(16).withMinute(0).withSecond(0).withNano(0);
            Event scienceFair = createEventAtPlace(
                    "midtownsciencefair",
                    "Midtown Science & Tech Fair",
                    "Annual science fair at Midtown School of Science & Technology. Projects range from AI chatbots to sticky polymer adhesives.",
                    peterAccount, midtownSchool, EventType.PRESENTIAL, EventStatus.PUBLISHED,
                    scienceStart, scienceEnd, 200);
            if (scienceFair != null) {
                created++;
                addScheduleIfEmpty(scienceFair, List.of(
                        buildItem("Project Setup & Registration",
                                "Students set up their exhibits in the gymnasium",
                                scienceStart, scienceStart.plusHours(1), 0,
                                List.of()),
                        buildItem("Judging Round 1",
                                "Panel of scientists evaluates each project",
                                scienceStart.plusHours(1), scienceStart.plusHours(3), 1,
                                List.of(participant("peterparker", "Peter Parker"),
                                        participant("nedleeds", "Ned Leeds"),
                                        participant("mjwatson", "MJ Watson"))),
                        buildItem("Guest Speaker: Tony Stark",
                                "An unexpected visit from Stark Industries' CEO",
                                scienceStart.plusHours(3), scienceStart.plusHours(4), 2,
                                List.of(participant("tonystark", "Tony Stark"))),
                        buildItem("Awards Ceremony",
                                "Top three projects receive Stark Industries internship offers",
                                scienceStart.plusHours(5), scienceEnd, 3,
                                List.of(participant("tonystark", "Tony Stark"),
                                        participant("peterparker", "Peter Parker")))
                ));
            }
        }

        // ── 6. ANOTHER "ALWAYS HAPPENING" — Natasha's online briefing ───────
        // Slightly different window: starts 1h ago, ends 3h from now
        {
            LocalDateTime briefStart = now.minusHours(1);
            LocalDateTime briefEnd   = now.plusHours(3);
            Event shieldBrief = createOnlineEvent(
                    "shieldsecuritybriefing",
                    "S.H.I.E.L.D. Global Security Briefing",
                    "Agent Romanoff hosts a live security briefing: current threat levels, field agent updates, and intel sharing. Level 4+ required.",
                    natashaAccount, EventType.ONLINE, EventStatus.PUBLISHED,
                    briefStart, briefEnd, null);
            if (shieldBrief != null) {
                created++;
                addScheduleIfEmpty(shieldBrief, List.of(
                        buildItem("Threat Assessment Update",
                                "Current global threat matrix and priority targets",
                                briefStart, briefStart.plusHours(1), 0,
                                List.of(participant("natasharomanoff", "Natasha Romanoff"))),
                        buildItem("Field Agent Reports",
                                "Status updates from active operations worldwide",
                                briefStart.plusHours(1), briefStart.plusHours(2).plusMinutes(30), 1,
                                List.of(participant("natasharomanoff", "Natasha Romanoff"),
                                        participant("steverogers", "Steve Rogers"))),
                        buildItem("Q&A & Intel Sharing",
                                "Open floor for intelligence exchange",
                                briefStart.plusHours(2).plusMinutes(30), briefEnd, 2,
                                List.of(participant("natasharomanoff", "Natasha Romanoff")))
                ));
            }
        }

        return created;
    }
}
