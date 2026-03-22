package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.model.Role;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.domain.repository.AddressRepository;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.category.domain.repository.CategoryRepository;
import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.country.domain.repository.CountryRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.model.PlaceFilter;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.placeOwner.domain.entity.PlaceOwner;
import com.wheres.api.placeOwner.domain.repository.PlaceOwnerRepository;
import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.region.domain.repository.RegionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.wheres.api.openingHour.domain.entity.OpeningHour;
import com.wheres.api.openingHour.domain.entity.ClosedDay;
import com.wheres.api.openingHour.domain.entity.WeeklyOpeningHours;
import java.time.LocalTime;
import com.wheres.api.timeZone.infrastructure.persistence.SpringDataTimeZoneRepository;
import com.wheres.api.timeZone.infrastructure.persistence.TimeZoneEntity;
import com.wheres.api.city.infrastructure.persistence.SpringDataCityRepository;
import com.wheres.api.city.infrastructure.persistence.CityEntity;
import com.wheres.api.street.infrastructure.persistence.SpringDataStreetRepository;
import com.wheres.api.street.infrastructure.persistence.StreetEntity;
import com.wheres.api.address.infrastructure.persistence.SpringDataAddressRepository;
import com.wheres.api.region.infrastructure.persistence.SpringDataRegionRepository;
import com.wheres.api.country.infrastructure.persistence.SpringDataCountryRepository;
import com.wheres.api.address.infrastructure.mapper.AddressMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Component
@Profile("dev")
@Order(2)
public class DevPlaceDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevPlaceDataInitializer.class);

    private static final UUID DETECTIVE_AGENCY_CATEGORY_ID = UUID.fromString("1a2b3c4d-5e6f-7a8b-9c0d-1e2f3a4b5c6d");
    private static final UUID RESTAURANT_CATEGORY_ID = UUID.fromString("2b3c4d5e-6f7a-8b9c-0d1e-2f3a4b5c6d7e");
    private static final UUID MANSION_CATEGORY_ID = UUID.fromString("3c4d5e6f-7a8b-9c0d-1e2f-3a4b5c6d7e8f");
    private static final UUID MUSEUM_CATEGORY_ID = UUID.fromString("4d5e6f7a-8b9c-0d1e-2f3a-4b5c6d7e8f9a");
    private static final UUID BEACH_CATEGORY_ID = UUID.fromString("5e6f7a8b-9c0d-1e2f-3a4b-5c6d7e8f9a0b");
    private static final UUID PARK_CATEGORY_ID = UUID.fromString("6f7a8b9c-0d1e-2f3a-4b5c-6d7e8f9a0b1c");
    private static final UUID FOOD_STAND_CATEGORY_ID = UUID.fromString("7a8b9c0d-1e2f-3a4b-5c6d-7e8f9a0b1c2d");
    private static final UUID TOUR_SERVICE_CATEGORY_ID = UUID.fromString("8b9c0d1e-2f3a-4b5c-6d7e-8f9a0b1c2d3e");
    private static final UUID PUBLIC_SQUARE_CATEGORY_ID = UUID.fromString("9c0d1e2f-3a4b-5c6d-7e8f-9a0b1c2d3e4f");

    private static final String USA_COUNTRY_CODE      = "USA";
    private static final String CALIFORNIA_REGION_CODE = "US-CA";
    private static final String NEW_YORK_REGION_CODE   = "US-NY";

    // Crystal Cove is fictional but inspired by California coastal towns — inland town center
    private static final BigDecimal CRYSTAL_COVE_LAT = new BigDecimal("33.5670");
    private static final BigDecimal CRYSTAL_COVE_LNG = new BigDecimal("-117.8260");

        private final PlaceRepository placeRepository;
        private final CategoryRepository categoryRepository;
        private final CountryRepository countryRepository;
        private final RegionRepository regionRepository;
        private final AddressRepository addressRepository;
        private final AccountRepository accountRepository;
        private final PlaceOwnerRepository placeOwnerRepository;

        public DevPlaceDataInitializer(PlaceRepository placeRepository,
                                                                   CategoryRepository categoryRepository,
                                                                   CountryRepository countryRepository,
                                                                   RegionRepository regionRepository,
                                                                   AddressRepository addressRepository,
                                                                   AccountRepository accountRepository,
                                                                   PlaceOwnerRepository placeOwnerRepository) {
                this.placeRepository = placeRepository;
                this.categoryRepository = categoryRepository;
                this.countryRepository = countryRepository;
                this.regionRepository = regionRepository;
                this.addressRepository = addressRepository;
                this.accountRepository = accountRepository;
                this.placeOwnerRepository = placeOwnerRepository;
        }

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Checking test places...");

        // Load accounts and create PlaceOwners
        Account fredAccount = accountRepository.findByUsername("fred@mysterymachine.com").orElse(null);
        Account velmaAccount = accountRepository.findByUsername("velma@mysterymachine.com").orElse(null);
        Account shaggyAccount = accountRepository.findByUsername("shaggy@mysterymachine.com").orElse(null);

        if (fredAccount == null || velmaAccount == null || shaggyAccount == null) {
            logger.warn("Test accounts not found. Skipping place creation.");
            return;
        }

        PlaceOwner fredOwner = getOrCreatePlaceOwner(fredAccount);
        PlaceOwner velmaOwner = getOrCreatePlaceOwner(velmaAccount);
        PlaceOwner shaggyOwner = getOrCreatePlaceOwner(shaggyAccount);

        Category detectiveAgency = categoryRepository.findById(DETECTIVE_AGENCY_CATEGORY_ID)
                .orElseThrow(() -> new RuntimeException("Detective Agency category not found"));
        Category restaurant = categoryRepository.findById(RESTAURANT_CATEGORY_ID)
                .orElseThrow(() -> new RuntimeException("Restaurant category not found"));
        Category mansion = categoryRepository.findById(MANSION_CATEGORY_ID)
                .orElseThrow(() -> new RuntimeException("Mansion category not found"));
        Category museum = categoryRepository.findById(MUSEUM_CATEGORY_ID)
                .orElseThrow(() -> new RuntimeException("Museum category not found"));
        Category beach = categoryRepository.findById(BEACH_CATEGORY_ID)
                .orElseThrow(() -> new RuntimeException("Beach category not found"));
        Category park = categoryRepository.findById(PARK_CATEGORY_ID)
                .orElseThrow(() -> new RuntimeException("Park category not found"));
        Category foodStand = categoryRepository.findById(FOOD_STAND_CATEGORY_ID)
                .orElseThrow(() -> new RuntimeException("Food Stand category not found"));
        Category tourService = categoryRepository.findById(TOUR_SERVICE_CATEGORY_ID)
                .orElseThrow(() -> new RuntimeException("Tour Service category not found"));
        Category publicSquare = categoryRepository.findById(PUBLIC_SQUARE_CATEGORY_ID)
                .orElseThrow(() -> new RuntimeException("Public Square category not found"));

        Country usa = countryRepository.findByCountryCode(USA_COUNTRY_CODE)
                .orElseThrow(() -> new RuntimeException("USA country not found"));
        Region california = regionRepository.findByRegionCodeAndCountry(CALIFORNIA_REGION_CODE, usa)
                .orElseThrow(() -> new RuntimeException("California region not found"));

        int created = 0;

        // --- Commercial places ---

        // Mystery Inc Headquarters (commercial) - owned by Fred — downtown
        created += createIfNotExists(
                "mysteryinc",
                "Mystery Inc.",
                "Where mysteries are solved! Home base of the Scooby-Doo gang.",
                detectiveAgency,
                usa,
                california,
                "Crystal Cove, CA",
                new BigDecimal("33.5672"), new BigDecimal("-117.8265"),
                PlaceFilter.builder().isCommercial(true).build(),
                fredOwner
        );

        // The Malt Shop - where Shaggy and Scooby eat (commercial) - owned by Shaggy — downtown
        created += createIfNotExists(
                "themaltshop",
                "The Malt Shop",
                "Best milkshakes in town! Shaggy and Scooby's favorite hangout.",
                restaurant,
                usa,
                california,
                "Crystal Cove, CA",
                new BigDecimal("33.5685"), new BigDecimal("-117.8248"),
                PlaceFilter.builder().isCommercial(true).build(),
                shaggyOwner
        );

        // --- Residence ---

        // Creepy Mansion - a typical Scooby-Doo haunted house (residence) - owned by Velma — hilltop outskirts
        created += createIfNotExists(
                "creepymansion",
                "Creepy Old Mansion",
                "Rumored to be haunted... but it's probably just Old Man Jenkins.",
                mansion,
                usa,
                california,
                "Outskirts of Crystal Cove, CA",
                new BigDecimal("33.5610"), new BigDecimal("-117.8195"),
                PlaceFilter.builder().isResidence(true).build(),
                velmaOwner
        );

        // --- Public space ---

        // Crystal Cove Museum (commercial + public space) - owned by Velma — near town center
        Place museumPlace = createIfNotExistsAndReturn(
                "crystalcovemuseum",
                "Crystal Cove Museum",
                "Home to mysterious artifacts and the occasional villain in disguise.",
                museum,
                usa,
                california,
                "Crystal Cove, CA",
                new BigDecimal("33.5695"), new BigDecimal("-117.8280"),
                PlaceFilter.builder().isCommercial(true).isPublicSpace(true).build(),
                velmaOwner
        );
        if (museumPlace != null) created++;

        // Scooby Snack Stand - inside the Museum (commercial, mobile - it's a cart!) - owned by Shaggy
        if (museumPlace != null) {
            created += createIfNotExistsWithParent(
                    "scoobyssnackstand",
                    "Scooby's Snack Stand",
                    "Zoinks! Get your Scooby Snacks here! Located inside the Crystal Cove Museum.",
                    foodStand,
                    museumPlace,
                    PlaceFilter.builder().isCommercial(true).isMobile(true).build(),
                    shaggyOwner
            );
        }

        // --- Nature ---

        // Crystal Cove Beach (nature + public space) - owned by Fred — on the coastline
        created += createIfNotExists(
                "crystalcovebeach",
                "Crystal Cove Beach",
                "The beach where the gang finds clues washed ashore. Watch out for sea monsters!",
                beach,
                usa,
                california,
                "Crystal Cove Beach, CA",
                new BigDecimal("33.5715"), new BigDecimal("-117.8360"),
                PlaceFilter.builder().isNature(true).isPublicSpace(true).build(),
                fredOwner
        );

        // Spooky Island Forest (nature) - owned by Velma — inland hills south of town
        created += createIfNotExists(
                "spookyforest",
                "Spooky Island Forest",
                "A dense, foggy forest full of mysterious sounds. Scooby-Dooby-Doo, where are you?",
                park,
                usa,
                california,
                "Spooky Island, Crystal Cove, CA",
                new BigDecimal("33.5620"), new BigDecimal("-117.8230"),
                PlaceFilter.builder().isNature(true).build(),
                velmaOwner
        );

        // --- Mobile ---

        // The Mystery Machine (mobile + commercial) - owned by Fred — parked downtown
        created += createIfNotExists(
                "mysterymachine",
                "The Mystery Machine",
                "The iconic van! Now offering mystery-solving tours around Crystal Cove.",
                tourService,
                usa,
                california,
                "Crystal Cove, CA",
                new BigDecimal("33.5678"), new BigDecimal("-117.8255"),
                PlaceFilter.builder().isCommercial(true).isMobile(true).build(),
                fredOwner
        );

        // --- Public space ---

        // Crystal Cove Town Square (public space) - owned by Fred — town center
        created += createIfNotExists(
                "crystalcovesquare",
                "Crystal Cove Town Square",
                "The heart of Crystal Cove. Where villains are unmasked and mysteries are revealed!",
                publicSquare,
                usa,
                california,
                "Town Square, Crystal Cove, CA",
                new BigDecimal("33.5665"), new BigDecimal("-117.8270"),
                PlaceFilter.builder().isPublicSpace(true).build(),
                fredOwner
        );

        // --- Residence ---

        // Rogers Residence (residence) - owned by Shaggy — residential area east of downtown
        created += createIfNotExists(
                "rogersresidence",
                "Rogers Residence",
                "Home sweet home for Shaggy and Scooby. The fridge is always empty.",
                mansion,
                usa,
                california,
                "Elm Street 42, Crystal Cove, CA",
                new BigDecimal("33.5645"), new BigDecimal("-117.8215"),
                PlaceFilter.builder().isResidence(true).build(),
                shaggyOwner
        );

                // --- Greenwich Village, New York ---
                Region newYork = regionRepository.findByRegionCodeAndCountry(NEW_YORK_REGION_CODE, usa).orElse(null);
                if (newYork != null) {
                        Account dylanAccount    = accountRepository.findByUsername("bobdylan@greenwich.com").orElse(null);
                        Account ginsbergAccount = accountRepository.findByUsername("allenginsberg@greenwich.com").orElse(null);
                        Account baezAccount     = accountRepository.findByUsername("joanbaez@greenwich.com").orElse(null);
                        Account vanRonkAccount  = accountRepository.findByUsername("davevanronk@greenwich.com").orElse(null);

                        if (dylanAccount != null && ginsbergAccount != null && baezAccount != null && vanRonkAccount != null) {
                                PlaceOwner dylanOwner    = getOrCreatePlaceOwner(dylanAccount);
                                PlaceOwner ginsbergOwner = getOrCreatePlaceOwner(ginsbergAccount);
                                PlaceOwner baezOwner     = getOrCreatePlaceOwner(baezAccount);
                                PlaceOwner vanRonkOwner  = getOrCreatePlaceOwner(vanRonkAccount);

                                created += createIfNotExists(
                                        "cafewha", "Cafe Wha?",
                                        "Legendary Greenwich Village music club where Bob Dylan first performed in 1961. " +
                                        "A launching pad for countless careers on MacDougal Street.",
                                        restaurant, usa, newYork, "115 MacDougal St, New York, NY 10012",
                                        new BigDecimal("40.7301"), new BigDecimal("-74.0006"),
                                        PlaceFilter.builder().isCommercial(true).build(), dylanOwner);

                                created += createIfNotExists(
                                        "bitterend", "The Bitter End",
                                        "NYC's oldest rock club, a cornerstone of the folk revival since 1961. Neil Young, Joni Mitchell and countless others graced this stage.",
                                        restaurant, usa, newYork, "147 Bleecker St, New York, NY 10012",
                                        new BigDecimal("40.7276"), new BigDecimal("-74.0005"),
                                        PlaceFilter.builder().isCommercial(true).build(), ginsbergOwner);

                                created += createIfNotExists(
                                        "whitehorsetavern", "White Horse Tavern",
                                        "Historic bohemian tavern on Hudson Street open since 1880. " +
                                        "A beloved haunt of Dylan Thomas, Jack Kerouac and the Greenwich Village literati.",
                                        restaurant, usa, newYork, "567 Hudson St, New York, NY 10014",
                                        new BigDecimal("40.7352"), new BigDecimal("-74.0080"),
                                        PlaceFilter.builder().isCommercial(true).build(), vanRonkOwner);

                                created += createIfNotExists(
                                        "washingtonsquarepark", "Washington Square Park",
                                        "The beating heart of Greenwich Village. Iconic arch, central fountain, chess tables, " +
                                        "and an open stage for outdoor folk music and street performers.",
                                        park, usa, newYork, "Washington Square, New York, NY 10012",
                                        new BigDecimal("40.7308"), new BigDecimal("-74.0023"),
                                        PlaceFilter.builder().isNature(true).isPublicSpace(true).build(), vanRonkOwner);

                                created += createIfNotExists(
                                        "villagevanguard", "Village Vanguard",
                                        "The world's most famous jazz club. A 7th Ave basement gem since 1935, where Miles Davis, Coltrane and Bill Evans recorded live albums.",
                                        restaurant, usa, newYork, "178 7th Ave S, New York, NY 10014",
                                        new BigDecimal("40.7355"), new BigDecimal("-74.0016"),
                                        PlaceFilter.builder().isCommercial(true).build(), baezOwner);

                                // Uri Levine places — Flatiron / Union Square (NYC startup hub)
                                Account uriAccount = accountRepository.findByUsername("uri@levine.vc").orElse(null);
                                if (uriAccount != null) {
                                        PlaceOwner uriOwner = getOrCreatePlaceOwner(uriAccount);

                                        created += createIfNotExists(
                                                "garagevcnyc", "Garage VC",
                                                "Uri Levine's NYC investment hub in the Flatiron District. Where startups get their wings and entrepreneurs find the push to change the world.",
                                                detectiveAgency, usa, newYork, "85 5th Ave, New York, NY 10003",
                                                new BigDecimal("40.7394"), new BigDecimal("-73.9926"),
                                                PlaceFilter.builder().isCommercial(true).build(), uriOwner);

                                        created += createIfNotExists(
                                                "techstarthubnyc", "TechStart Hub NYC",
                                                "Manhattan's premier innovation space for founders, investors and builders. Host to pitch nights, workshops and product demos every year.",
                                                publicSquare, usa, newYork, "902 Broadway, New York, NY 10010",
                                                new BigDecimal("40.7397"), new BigDecimal("-73.9898"),
                                                PlaceFilter.builder().isCommercial(true).isPublicSpace(true).build(), uriOwner);
                                }
                        }
                } else {
                        logger.warn("Region US-NY not found — skipping Greenwich Village places.");
                }

                // --- Spider-Man / Avengers universe — Midtown & Downtown Manhattan ---
                Region newYorkForMarvel = regionRepository.findByRegionCodeAndCountry(NEW_YORK_REGION_CODE, usa).orElse(null);
                if (newYorkForMarvel != null) {
                        Account peterAccount   = accountRepository.findByUsername("peter@dailybugle.com").orElse(null);
                        Account tonyAccount    = accountRepository.findByUsername("tony@starkindustries.com").orElse(null);
                        Account steveAccount   = accountRepository.findByUsername("steve@avengers.org").orElse(null);
                        Account natashaAccount = accountRepository.findByUsername("natasha@avengers.org").orElse(null);

                        if (peterAccount != null && tonyAccount != null && steveAccount != null && natashaAccount != null) {
                                PlaceOwner peterOwner   = getOrCreatePlaceOwner(peterAccount);
                                PlaceOwner tonyOwner    = getOrCreatePlaceOwner(tonyAccount);
                                PlaceOwner steveOwner   = getOrCreatePlaceOwner(steveAccount);
                                PlaceOwner natashaOwner = getOrCreatePlaceOwner(natashaAccount);

                                created += createIfNotExists(
                                        "starktower", "Stark Tower",
                                        "Avengers Tower. The shining beacon of Midtown Manhattan. Home to Stark Industries R&D and the Avengers' command center.",
                                        publicSquare, usa, newYorkForMarvel, "200 Park Ave, New York, NY 10166",
                                        new BigDecimal("40.7527"), new BigDecimal("-73.9772"),
                                        PlaceFilter.builder().isCommercial(true).isPublicSpace(true).build(), tonyOwner);

                                created += createIfNotExists(
                                        "dailybugle", "The Daily Bugle",
                                        "New York's #1 source for news — especially Spider-Man sightings. J. Jonah Jameson wants pictures!",
                                        publicSquare, usa, newYorkForMarvel, "39th St & Broadway, New York, NY 10018",
                                        new BigDecimal("40.7534"), new BigDecimal("-73.9878"),
                                        PlaceFilter.builder().isCommercial(true).build(), peterOwner);

                                created += createIfNotExists(
                                        "avengerscompound", "Avengers Compound",
                                        "The Avengers' upstate training and operations facility. Earth's mightiest heroes assemble here.",
                                        detectiveAgency, usa, newYorkForMarvel, "Upstate New York",
                                        new BigDecimal("41.0534"), new BigDecimal("-73.7949"),
                                        PlaceFilter.builder().isCommercial(true).isPublicSpace(true).build(), steveOwner);

                                created += createIfNotExists(
                                        "midtownschooloftech", "Midtown School of Science & Technology",
                                        "Queens' premier STEM high school. Home to Academic Decathlon champions and at least one spider-powered student.",
                                        museum, usa, newYorkForMarvel, "Forest Hills, Queens, NY 11375",
                                        new BigDecimal("40.7182"), new BigDecimal("-73.8456"),
                                        PlaceFilter.builder().isPublicSpace(true).build(), peterOwner);

                                created += createIfNotExists(
                                        "shieldheadquarters", "S.H.I.E.L.D. Safe House",
                                        "Officially this building doesn't exist. Unofficially, it's where Natasha keeps her backup gear.",
                                        detectiveAgency, usa, newYorkForMarvel, "Hell's Kitchen, New York, NY 10036",
                                        new BigDecimal("40.7623"), new BigDecimal("-73.9950"),
                                        PlaceFilter.builder().isCommercial(true).build(), natashaOwner);
                        }

                        // Opening hours for Marvel places
                        populateOpeningHoursIfMissing("starktower");
                        populateOpeningHoursIfMissing("dailybugle");
                        populateOpeningHoursIfMissing("avengerscompound");
                        populateOpeningHoursIfMissing("midtownschooloftech");
                        populateOpeningHoursIfMissing("shieldheadquarters");
                }

                if (created > 0) {
                        logger.info("Created {} new test place(s)", created);
                } else {
                        logger.info("All test places already exist");
                }

                // Populate opening hours for some of the created/test places if they don't have any
                populateOpeningHoursIfMissing("themaltshop");
                populateOpeningHoursIfMissing("crystalcovemuseum");
                populateOpeningHoursIfMissing("scoobyssnackstand");
                populateOpeningHoursIfMissing("crystalcovebeach");
                populateOpeningHoursIfMissing("crystalcovesquare");
                populateOpeningHoursIfMissing("mysterymachine");
                populateOpeningHoursIfMissing("cafewha");
                populateOpeningHoursIfMissing("bitterend");
                populateOpeningHoursIfMissing("whitehorsetavern");
                populateOpeningHoursIfMissing("washingtonsquarepark");
                populateOpeningHoursIfMissing("villagevanguard");
                populateOpeningHoursIfMissing("garagevcnyc");
                populateOpeningHoursIfMissing("techstarthubnyc");

                // Seed tags
                seedTagsIfEmpty("themaltshop",         List.of("Milkshakes", "Comfort Food", "Pet Friendly", "Cash Only", "Retro Vibes"));
                seedTagsIfEmpty("mysteryinc",          List.of("Historic", "Guided Tours", "Mystery Themed", "Group Friendly"));
                seedTagsIfEmpty("crystalcovebeach",    List.of("Outdoor", "Dog Friendly", "Free Entry", "Scenic Views", "Swimming"));
                seedTagsIfEmpty("crystalcovesquare",   List.of("Open Air", "Events", "Free Entry", "Family Friendly"));
                seedTagsIfEmpty("spookyforest",        List.of("Nature", "Hiking", "Photography", "Off the Beaten Path"));
                seedTagsIfEmpty("mysterymachine",      List.of("Mobile", "Tours", "Unique Experience", "Photo Spot"));
                seedTagsIfEmpty("cafewha",             List.of("Live Music", "Historic Venue", "Standing Room", "Bar", "Iconic"));
                seedTagsIfEmpty("bitterend",           List.of("Live Music", "Rock Club", "Bar", "NYC Landmark", "Intimate"));
                seedTagsIfEmpty("villagevanguard",     List.of("Jazz", "Legendary", "Intimate", "Bar", "No Talking"));
                seedTagsIfEmpty("washingtonsquarepark",List.of("Free Entry", "Open Air", "Dog Friendly", "Street Performers", "Iconic"));
                seedTagsIfEmpty("creepymansion",       List.of("Historic", "Guided Tours", "Haunted", "Photography", "Spooky"));
                seedTagsIfEmpty("crystalcovemuseum",   List.of("Museum", "History", "Artifacts", "Family Friendly", "Educational"));
                seedTagsIfEmpty("garagevcnyc",         List.of("Startup", "Coworking", "Networking", "Investment", "NYC"));
                seedTagsIfEmpty("techstarthubnyc",     List.of("Event Space", "Tech", "Startup", "Pitch Events", "Innovation"));
                seedTagsIfEmpty("starktower",          List.of("Iconic", "Tech", "Midtown", "Landmark", "Tours"));
                seedTagsIfEmpty("dailybugle",          List.of("Press", "NYC", "Historic", "Newsroom", "Midtown"));

                // Seed about texts
                seedAboutIfMissing("themaltshop",
                    "The Malt Shop is Crystal Cove's iconic diner and the undisputed social hub for locals since 1957. " +
                    "Famous for its handcrafted milkshakes in over 30 flavors, burgers cooked to order, and retro décor straight out of a 1950s film set. " +
                    "Cash only — but the shake is worth every cent.");
                seedAboutIfMissing("mysteryinc",
                    "Mystery Incorporated is Crystal Cove's official detective agency, founded by Fred, Daphne, Velma, Shaggy, and Scooby-Doo. " +
                    "The agency has cracked over 200 mysteries — from haunted mansions to corporate fraud — while keeping the town's mythology of cursed treasure firmly in the spotlight. " +
                    "Guided tours of the headquarters run every Saturday morning.");
                seedAboutIfMissing("creepymansion",
                    "The Creepy Mansion has watched over Crystal Cove from its clifftop perch for more than a century. " +
                    "Part Gothic estate, part local legend, it has been the backdrop for dozens of Mystery Inc. investigations and countless ghost stories. " +
                    "Despite its eerie reputation, daytime tours reveal a remarkable Victorian interior: original furniture, hidden passages, and a gallery of vintage portraits whose eyes seem to follow you. Night tours available for the brave.");
                seedAboutIfMissing("crystalcovebeach",
                    "Crystal Cove Beach stretches for miles along the California coastline, offering crystal-clear waters and golden sand. " +
                    "A favorite spot for surfing, swimming, tide pool exploration, and evening bonfires. " +
                    "Dogs are welcome in the designated northern section, and the beach hosts seasonal events including the annual Clue Hunt.");
                seedAboutIfMissing("crystalcovemuseum",
                    "Founded in 1923, the Crystal Cove Natural and Historical Museum houses the region's most significant collection of Pre-Columbian artifacts, local fossils, and documents from the town's original Spanish settlement. " +
                    "Several of its galleries gained national attention after a series of 'supernatural' thefts — all later solved by Mystery Inc. " +
                    "The museum now features enhanced security and a brand-new interactive archaeology wing.");
                seedAboutIfMissing("cafewha",
                    "Café Wha? opened on MacDougal Street in 1959 and quickly became the nerve center of the Greenwich Village folk revival. " +
                    "Bob Dylan played here on his first night in New York City. Jimi Hendrix formed his first band on this very stage. " +
                    "The room hasn't changed much — low ceiling, dim lights, mismatched chairs — and the spirit is the same: young artists, hungry audiences, and music that can change the world.");
                seedAboutIfMissing("bitterend",
                    "The Bitter End has been nurturing New York City's songwriting talent since 1961, making it one of the longest-running live music clubs in the country. " +
                    "The room has seen Billy Joel playing residencies before anyone knew his name, Joni Mitchell testing new material, and a thousand more acts that went on to define American music. " +
                    "Stop in any night of the week for something worth remembering.");
                seedAboutIfMissing("villagevanguard",
                    "No jazz room on earth carries more weight than the Village Vanguard. Since 1935, the basement wedge on West 7th has hosted Miles Davis, John Coltrane, Sonny Rollins, and virtually every figure who shaped modern jazz. " +
                    "The Monday night Vanguard Jazz Orchestra has played every single Monday without interruption since 1966. " +
                    "Arrive early, silence your phone, and just listen.");
                seedAboutIfMissing("whitehorsetavern",
                    "The White Horse Tavern has been pouring drinks on Hudson Street since 1880. Dylan Thomas ran up a considerable tab here in his final years, and the bar remains a pilgrimage site for literary types who want to drink where the poets drank. " +
                    "The interior — dark wood, pressed-tin ceiling, old photos — has barely changed in a hundred years. Order a pint and stay a while.");
                seedAboutIfMissing("garagevcnyc",
                    "Garage VC is a venture capital firm and innovation hub based in Manhattan, focused on early-stage startups solving real-world urban problems. " +
                    "The space doubles as a coworking environment and hosts regular pitch nights, demo days, and networking events open to the broader startup community.");
                seedAboutIfMissing("starktower",
                    "Stark Tower is the New York City headquarters of Stark Industries, the global leader in clean energy and advanced technology. " +
                    "The iconic building, recognizable by the glowing 'A' atop its facade, houses research labs, executive offices, and the Iron Man suit vault. " +
                    "Public observation deck tours are available on weekdays.");

                // Seed phone numbers for commercial places
                seedPhoneIfMissing("themaltshop",        "1",  "555-0201");
                seedPhoneIfMissing("crystalcovemuseum",  "1",  "555-0202");
                seedPhoneIfMissing("mysteryinc",         "1",  "555-0203");
                seedPhoneIfMissing("mysterymachine",     "1",  "555-0204");
                seedPhoneIfMissing("cafewha",            "1",  "212-254-3706");
                seedPhoneIfMissing("bitterend",          "1",  "212-673-7030");
                seedPhoneIfMissing("whitehorsetavern",   "1",  "212-989-3956");
                seedPhoneIfMissing("villagevanguard",    "1",  "212-255-4037");
                seedPhoneIfMissing("garagevcnyc",        "1",  "212-555-0301");
                seedPhoneIfMissing("techstarthubnyc",    "1",  "212-555-0302");
                seedPhoneIfMissing("starktower",         "1",  "212-970-4700");
                seedPhoneIfMissing("dailybugle",         "1",  "212-555-2468");
    }

    private void seedAboutIfMissing(String aliasName, String about) {
        placeRepository.findByAliasName(aliasName).ifPresent(place -> {
            if (place.getAbout() == null || place.getAbout().isBlank()) {
                place.setAbout(about);
                placeRepository.save(place);
                logger.info("Seeded about for place @{}", aliasName);
            }
        });
    }

    private void seedPhoneIfMissing(String aliasName, String countryCode, String number) {
        placeRepository.findByAliasName(aliasName).ifPresent(place -> {
            if (place.getPhoneNumber() == null || place.getPhoneNumber().getNumber() == null
                    || place.getPhoneNumber().getNumber().isBlank()) {
                place.setPhoneNumber(
                    com.wheres.api.shared.feature.domain.entity.PhoneNumber.builder()
                        .countryCode(countryCode).number(number).build());
                placeRepository.save(place);
                logger.info("Seeded phone for place @{}", aliasName);
            }
        });
    }

    private void seedTagsIfEmpty(String aliasName, List<String> tags) {
        placeRepository.findByAliasName(aliasName).ifPresent(place -> {
            if (place.getTags() == null || place.getTags().isEmpty()) {
                place.setTags(tags);
                placeRepository.save(place);
                logger.info("Seeded tags for place @{}", aliasName);
            }
        });
    }

        private void populateOpeningHoursIfMissing(String aliasName) {
                var maybePlace = placeRepository.findByAliasName(aliasName);
                if (maybePlace.isEmpty()) return;
                Place place = maybePlace.get();
                if (place.getWeeklyOpeningHours() == null) {
                    place.setWeeklyOpeningHours(new WeeklyOpeningHours());
                }
                var existing = place.getOpeningHours();
                if (existing != null && !existing.isEmpty()) {
                        return; // already has opening hours
                }

                try {
                        switch (aliasName) {
                                case "themaltshop":
                                        // Mon-Fri 09:00-21:00 (2..6), Sat 10:00-22:00 (7), Sun closed (1)
                                        for (int d = 2; d <= 6; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(9, 0)).closingTime(LocalTime.of(21, 0)).build());
                                        }
                                        place.addOpeningHour(7, OpeningHour.builder().dayOfWeek(7)
                                                        .openingTime(LocalTime.of(10, 0)).closingTime(LocalTime.of(22, 0)).build());
                                        place.addClosedDay(new ClosedDay(1));
                                        break;
                                case "crystalcovemuseum":
                                        // Mon-Fri 10:00-18:00 (2..6), Sat-Sun 10:00-20:00 (7,1)
                                        for (int d = 2; d <= 6; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(10, 0)).closingTime(LocalTime.of(18, 0)).build());
                                        }
                                                                                place.addOpeningHour(7, OpeningHour.builder().dayOfWeek(7)
                                                                                                                .openingTime(LocalTime.of(10, 0)).closingTime(LocalTime.of(20, 0)).build());
                                                                                place.addOpeningHour(1, OpeningHour.builder().dayOfWeek(1)
                                                                                                                .openingTime(LocalTime.of(10, 0)).closingTime(LocalTime.of(20, 0)).build());
                                                                                break;
                                case "crystalcovebeach":
                                        // Beach: open daily 00:00-23:59 (1..7)
                                        for (int d = 1; d <= 7; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(0, 0)).closingTime(LocalTime.of(23, 59)).build());
                                        }
                                        break;
                                case "crystalcovesquare":
                                        // Town square: daily 06:00-22:00
                                        for (int d = 1; d <= 7; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(6, 0)).closingTime(LocalTime.of(22, 0)).build());
                                        }
                                        break;
                                case "mysterymachine":
                                        // Mobile service: Mon-Sat 08:00-18:00, Sun closed
                                        for (int d = 2; d <= 7; d++) {
                                                if (d == 1) continue;
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(8, 0)).closingTime(LocalTime.of(18, 0)).build());
                                        }
                                        place.addClosedDay(new ClosedDay(1));
                                        break;
                                // Greenwich Village venues
                                case "cafewha":
                                        // Tue-Sun 20:00-23:59, Mon closed
                                        for (int d = 3; d <= 7; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(20, 0)).closingTime(LocalTime.of(23, 59)).build());
                                        }
                                        place.addOpeningHour(1, OpeningHour.builder().dayOfWeek(1)
                                                        .openingTime(LocalTime.of(20, 0)).closingTime(LocalTime.of(23, 59)).build());
                                        place.addClosedDay(new ClosedDay(2));
                                        break;
                                case "bitterend":
                                        // Wed-Sun 19:30-23:59, Mon-Tue closed
                                        for (int d = 4; d <= 7; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(19, 30)).closingTime(LocalTime.of(23, 59)).build());
                                        }
                                        place.addOpeningHour(1, OpeningHour.builder().dayOfWeek(1)
                                                        .openingTime(LocalTime.of(19, 30)).closingTime(LocalTime.of(23, 59)).build());
                                        place.addClosedDay(new ClosedDay(2));
                                        place.addClosedDay(new ClosedDay(3));
                                        break;
                                case "whitehorsetavern":
                                        // Daily 11:00-23:59
                                        for (int d = 1; d <= 7; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(11, 0)).closingTime(LocalTime.of(23, 59)).build());
                                        }
                                        break;
                                case "washingtonsquarepark":
                                        // Daily 06:00-22:00
                                        for (int d = 1; d <= 7; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(6, 0)).closingTime(LocalTime.of(22, 0)).build());
                                        }
                                        break;
                                case "villagevanguard":
                                        // Tue-Sun 19:00-23:59, Mon closed
                                        for (int d = 3; d <= 7; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(19, 0)).closingTime(LocalTime.of(23, 59)).build());
                                        }
                                        place.addOpeningHour(1, OpeningHour.builder().dayOfWeek(1)
                                                        .openingTime(LocalTime.of(19, 0)).closingTime(LocalTime.of(23, 59)).build());
                                        place.addClosedDay(new ClosedDay(2));
                                        break;
                                // Uri Levine places
                                case "garagevcnyc":
                                        // Mon-Fri 08:00-20:00, Sat-Sun closed
                                        for (int d = 2; d <= 6; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(8, 0)).closingTime(LocalTime.of(20, 0)).build());
                                        }
                                        place.addClosedDay(new ClosedDay(7));
                                        place.addClosedDay(new ClosedDay(1));
                                        break;
                                case "techstarthubnyc":
                                        // Daily 08:00-22:00 (event space)
                                        for (int d = 1; d <= 7; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(8, 0)).closingTime(LocalTime.of(22, 0)).build());
                                        }
                                        break;
                                // Marvel / Avengers places
                                case "starktower":
                                        // Daily 00:00-23:59 (Avengers never sleep)
                                        for (int d = 1; d <= 7; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(0, 0)).closingTime(LocalTime.of(23, 59)).build());
                                        }
                                        break;
                                case "dailybugle":
                                        // Mon-Fri 06:00-22:00, Sat 08:00-18:00, Sun closed
                                        for (int d = 2; d <= 6; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(6, 0)).closingTime(LocalTime.of(22, 0)).build());
                                        }
                                        place.addOpeningHour(7, OpeningHour.builder().dayOfWeek(7)
                                                        .openingTime(LocalTime.of(8, 0)).closingTime(LocalTime.of(18, 0)).build());
                                        place.addClosedDay(new ClosedDay(1));
                                        break;
                                case "avengerscompound":
                                        // Daily 00:00-23:59
                                        for (int d = 1; d <= 7; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(0, 0)).closingTime(LocalTime.of(23, 59)).build());
                                        }
                                        break;
                                case "midtownschooloftech":
                                        // Mon-Fri 07:00-18:00, Sat-Sun closed
                                        for (int d = 2; d <= 6; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(7, 0)).closingTime(LocalTime.of(18, 0)).build());
                                        }
                                        place.addClosedDay(new ClosedDay(7));
                                        place.addClosedDay(new ClosedDay(1));
                                        break;
                                case "shieldheadquarters":
                                        // Daily 00:00-23:59 (spies work 24/7)
                                        for (int d = 1; d <= 7; d++) {
                                                place.addOpeningHour(d, OpeningHour.builder().dayOfWeek(d)
                                                                .openingTime(LocalTime.of(0, 0)).closingTime(LocalTime.of(23, 59)).build());
                                        }
                                        break;
                                default:
                                        break;
                        }
                        placeRepository.save(place);
                        logger.info("Populated opening hours for {}", aliasName);
                } catch (Exception e) {
                        logger.warn("Failed to populate opening hours for {}: {}", aliasName, e.getMessage());
                }
        }

    private int createIfNotExists(String aliasName, String name, String description, Category category,
                                   Country country, Region region, String formattedAddress, PlaceFilter filter,
                                   PlaceOwner owner) {
                var existingOpt = placeRepository.findByAliasName(aliasName);
                if (existingOpt.isPresent()) {
                        var existing = existingOpt.get();
                        try {
                                var profile = existing.getProfile();
                                if (profile != null && (profile.getPhotoUrl() == null || profile.getPhotoUrl().isBlank())) {
                                        java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("places", aliasName, existing.getId(), "profile-photos");
                                                logger.debug("DevPlaceDataInitializer: moveAliasFilesToId returned {} photos for existing {}", photos.size(), aliasName);
                                                if (!photos.isEmpty()) {
                                                        logger.info("DevPlaceDataInitializer: attaching photo {} to existing place {}", photos.get(0), aliasName);
                                                        existing.getProfile().setPhotoUrl(photos.get(0));
                                                        placeRepository.save(existing);
                                                        logger.info("Attached seeded photo to existing place {}", aliasName);
                                                }
                                }
                        } catch (Exception e) {
                                logger.warn("Failed to attach seeded photo for existing place {}: {}", aliasName, e.getMessage());
                        }
                        return 0;
                }
        Place place = createTestPlace(aliasName, name, description, category, country, region, formattedAddress, null, filter, owner);
        logger.info("Created test place: {} with alias @{} in {}", place.getName(), place.getAliasName(), formattedAddress);
        return 1;
    }

    /** Overload that accepts explicit coordinates (used for non-Crystal-Cove places). */
    private int createIfNotExists(String aliasName, String name, String description, Category category,
                                   Country country, Region region, String formattedAddress,
                                   BigDecimal lat, BigDecimal lng, PlaceFilter filter, PlaceOwner owner) {
                var existingOpt = placeRepository.findByAliasName(aliasName);
                if (existingOpt.isPresent()) {
                        var existing = existingOpt.get();
                        try {
                                var profile = existing.getProfile();
                                if (profile != null && (profile.getPhotoUrl() == null || profile.getPhotoUrl().isBlank())) {
                                        java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("places", aliasName, existing.getId(), "profile-photos");
                                        if (!photos.isEmpty()) {
                                                existing.getProfile().setPhotoUrl(photos.get(0));
                                                placeRepository.save(existing);
                                                logger.info("Attached seeded photo to existing place {}", aliasName);
                                        }
                                }
                        } catch (Exception e) {
                                logger.warn("Failed to attach seeded photo for existing place {}: {}", aliasName, e.getMessage());
                        }
                        return 0;
                }
        Alias alias = Alias.builder().aliasName(aliasName).aliasType(AliasType.PLACE).build();
        com.wheres.api.shared.feature.domain.entity.Profile profile = new com.wheres.api.shared.feature.domain.entity.Profile();
        profile.setName(name);
        profile.setDescription(description);
        Address addr = Address.builder()
                .formattedAddress(formattedAddress)
                .country(country).region(region)
                .latitude(lat).longitude(lng)
                .build();
        Address savedAddress = addressRepository.save(addr);
        Place place = Place.builder()
                .alias(alias).profile(profile)
                .category(category).address(savedAddress)
                .placeFilter(filter).placeOwner(owner)
                .build();
        Place saved = placeRepository.save(place);
        try {
            java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("places", aliasName, saved.getId(), "profile-photos");
            if (!photos.isEmpty()) {
                saved.getProfile().setPhotoUrl(photos.get(0));
                placeRepository.save(saved);
            }
        } catch (Exception e) {
            logger.warn("Failed to attach seeded photo for place {}: {}", aliasName, e.getMessage());
        }
        logger.info("Created test place: {} with alias @{} in {}", saved.getName(), saved.getAliasName(), formattedAddress);
        return 1;
    }

    private Place createIfNotExistsAndReturn(String aliasName, String name, String description, Category category,
                                              Country country, Region region, String formattedAddress, PlaceFilter filter,
                                              PlaceOwner owner) {
        var existing = placeRepository.findByAliasName(aliasName);
        if (existing.isPresent()) {
            return existing.get();
        }
        Place place = createTestPlace(aliasName, name, description, category, country, region, formattedAddress, null, filter, owner);
        logger.info("Created test place: {} with alias @{} in {}", place.getName(), place.getAliasName(), formattedAddress);
        return place;
    }

    private Place createIfNotExistsAndReturn(String aliasName, String name, String description, Category category,
                                              Country country, Region region, String formattedAddress,
                                              BigDecimal lat, BigDecimal lng, PlaceFilter filter,
                                              PlaceOwner owner) {
        var existing = placeRepository.findByAliasName(aliasName);
        if (existing.isPresent()) {
            return existing.get();
        }
        Alias alias = Alias.builder().aliasName(aliasName).aliasType(AliasType.PLACE).build();
        com.wheres.api.shared.feature.domain.entity.Profile profile = new com.wheres.api.shared.feature.domain.entity.Profile();
        profile.setName(name);
        profile.setDescription(description);
        Address addr = Address.builder()
                .formattedAddress(formattedAddress)
                .country(country).region(region)
                .latitude(lat).longitude(lng)
                .build();
        Address savedAddress = addressRepository.save(addr);
        Place place = Place.builder()
                .alias(alias).profile(profile)
                .category(category).address(savedAddress)
                .placeFilter(filter).placeOwner(owner)
                .build();
        Place saved = placeRepository.save(place);
        try {
            java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("places", aliasName, saved.getId(), "profile-photos");
            if (!photos.isEmpty()) {
                saved.getProfile().setPhotoUrl(photos.get(0));
                saved = placeRepository.save(saved);
            }
        } catch (Exception e) {
            logger.warn("Failed to attach seeded photo for place {}: {}", aliasName, e.getMessage());
        }
        logger.info("Created test place: {} with alias @{} in {}", saved.getName(), saved.getAliasName(), formattedAddress);
        return saved;
    }

    private int createIfNotExistsWithParent(String aliasName, String name, String description, Category category,
                                            Place parentPlace, PlaceFilter filter, PlaceOwner owner) {
        if (placeRepository.findByAliasName(aliasName).isPresent()) {
            return 0;
        }
        Place place = createTestPlaceWithParent(aliasName, name, description, category, parentPlace, filter, owner);
        logger.info("Created test place: {} with alias @{} inside @{} (inherits address)",
                place.getName(), place.getAliasName(), parentPlace.getAliasName());
        return 1;
    }

    private Place createTestPlace(String aliasName, String name, String description, Category category,
                                  Country country, Region region, String formattedAddress, Place parentPlace,
                                  PlaceFilter filter, PlaceOwner owner) {
        Alias alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.PLACE)
                .build();

        com.wheres.api.shared.feature.domain.entity.Profile profile = new com.wheres.api.shared.feature.domain.entity.Profile();
        profile.setName(name);
        profile.setDescription(description);

                // Persist or reuse an Address so JPA does not complain about transient references
                Address savedAddress;
                var maybeAddress = addressRepository.findByFormattedAddress(formattedAddress);
                if (maybeAddress.isPresent()) {
                        Address existingAddr = maybeAddress.get();
                        boolean inUse = placeRepository.findAll().stream()
                                .anyMatch(p -> p.getAddress() != null && existingAddr.getId() != null && existingAddr.getId().equals(p.getAddress().getId()));
                        if (inUse) {
                                // address already associated with another Place (places.address_id is unique)
                                Address addr = Address.builder()
                                        .formattedAddress(formattedAddress)
                                        .country(country)
                                        .region(region)
                                        .latitude(CRYSTAL_COVE_LAT)
                                        .longitude(CRYSTAL_COVE_LNG)
                                        .build();
                                savedAddress = addressRepository.save(addr);
                        } else {
                                savedAddress = existingAddr;
                        }
                } else {
                        Address addr = Address.builder()
                                        .formattedAddress(formattedAddress)
                                        .country(country)
                                        .region(region)
                                        .latitude(CRYSTAL_COVE_LAT)
                                        .longitude(CRYSTAL_COVE_LNG)
                                        .build();
                        savedAddress = addressRepository.save(addr);
                }

                Place place = Place.builder()
                                .alias(alias)
                                .profile(profile)
                                .category(category)
                                .address(savedAddress)
                                .parentPlace(parentPlace)
                                .placeFilter(filter)
                                .placeOwner(owner)
                                .build();

                // Persist first so JPA assigns an id
                Place saved = placeRepository.save(place);

                // Attach seeded profile photo if present
                try {
                        java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("places", aliasName, saved.getId(), "profile-photos");
                        logger.debug("DevPlaceDataInitializer: moveAliasFilesToId returned {} photos for new {}", photos.size(), aliasName);
                        if (!photos.isEmpty()) {
                                logger.info("DevPlaceDataInitializer: attaching photo {} to new place {}", photos.get(0), aliasName);
                                saved.getProfile().setPhotoUrl(photos.get(0));
                                saved = placeRepository.save(saved);
                                logger.info("Attached seeded photo to new place {}", aliasName);
                        }
                } catch (Exception e) {
                        logger.warn("Failed to attach seeded photo for place {}: {}", aliasName, e.getMessage());
                }

                return saved;
    }

    /**
     * Creates a place that inherits its address from a parent place.
     * Useful for places inside other places (e.g., food court in a mall).
     */
    private Place createTestPlaceWithParent(String aliasName, String name, String description,
                                            Category category, Place parentPlace, PlaceFilter filter,
                                            PlaceOwner owner) {
        Alias alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.PLACE)
                .build();

        com.wheres.api.shared.feature.domain.entity.Profile profile = new com.wheres.api.shared.feature.domain.entity.Profile();
        profile.setName(name);
        profile.setDescription(description);

        // No address - will inherit from parent
                Place place = Place.builder()
                                .alias(alias)
                                .profile(profile)
                                .category(category)
                                .parentPlace(parentPlace)
                                .placeFilter(filter)
                                .placeOwner(owner)
                                .build();

                // Persist then attach any seeded photo
                Place saved = placeRepository.save(place);
                try {
                        java.util.List<String> photos = DevSeedFileHelper.moveAliasFilesToId("places", aliasName, saved.getId(), "profile-photos");
                        if (!photos.isEmpty()) {
                                saved.getProfile().setPhotoUrl(photos.get(0));
                                saved = placeRepository.save(saved);
                        }
                } catch (Exception e) {
                        logger.warn("Failed to attach seeded photo for place {}: {}", aliasName, e.getMessage());
                }
                return saved;
    }

    private PlaceOwner getOrCreatePlaceOwner(Account account) {
        return placeOwnerRepository.findByAccountId(account.getId())
                .orElseGet(() -> {
                    PlaceOwner newOwner = PlaceOwner.builder()
                            .account(account)
                            .build();
                    PlaceOwner saved = placeOwnerRepository.save(newOwner);
                    // Assign ROLE_PLACE_OWNER if missing
                    if (!account.getRoles().contains(Role.ROLE_PLACE_OWNER)) {
                        account.addRole(Role.ROLE_PLACE_OWNER);
                        accountRepository.save(account);
                    }
                    logger.info("Created PlaceOwner for account {}", account.getUsername());
                    return saved;
                });
    }
}
