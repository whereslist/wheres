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

    private static final String USA_COUNTRY_CODE = "USA";
    private static final String CALIFORNIA_REGION_CODE = "US-CA";

    // Crystal Cove is fictional but inspired by California coastal towns
    // Using approximate coordinates for a generic California coastal location
    private static final BigDecimal CRYSTAL_COVE_LAT = new BigDecimal("33.5669");
    private static final BigDecimal CRYSTAL_COVE_LNG = new BigDecimal("-117.8340");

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

        // Mystery Inc Headquarters (commercial) - owned by Fred
        created += createIfNotExists(
                "mysteryinc",
                "Mystery Inc.",
                "Where mysteries are solved! Home base of the Scooby-Doo gang.",
                detectiveAgency,
                usa,
                california,
                "Crystal Cove, CA",
                PlaceFilter.builder().isCommercial(true).build(),
                fredOwner
        );

        // The Malt Shop - where Shaggy and Scooby eat (commercial) - owned by Shaggy
        created += createIfNotExists(
                "themaltshop",
                "The Malt Shop",
                "Best milkshakes in town! Shaggy and Scooby's favorite hangout.",
                restaurant,
                usa,
                california,
                "Crystal Cove, CA",
                PlaceFilter.builder().isCommercial(true).build(),
                shaggyOwner
        );

        // --- Residence ---

        // Creepy Mansion - a typical Scooby-Doo haunted house (residence) - owned by Velma
        created += createIfNotExists(
                "creepymansion",
                "Creepy Old Mansion",
                "Rumored to be haunted... but it's probably just Old Man Jenkins.",
                mansion,
                usa,
                california,
                "Outskirts of Crystal Cove, CA",
                PlaceFilter.builder().isResidence(true).build(),
                velmaOwner
        );

        // --- Public space ---

        // Crystal Cove Museum (commercial + public space) - owned by Velma
        Place museumPlace = createIfNotExistsAndReturn(
                "crystalcovemuseum",
                "Crystal Cove Museum",
                "Home to mysterious artifacts and the occasional villain in disguise.",
                museum,
                usa,
                california,
                "Crystal Cove, CA",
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

        // Crystal Cove Beach (nature + public space) - owned by Fred
        created += createIfNotExists(
                "crystalcovebeach",
                "Crystal Cove Beach",
                "The beach where the gang finds clues washed ashore. Watch out for sea monsters!",
                beach,
                usa,
                california,
                "Crystal Cove Beach, CA",
                PlaceFilter.builder().isNature(true).isPublicSpace(true).build(),
                fredOwner
        );

        // Spooky Island Forest (nature) - owned by Velma
        created += createIfNotExists(
                "spookyforest",
                "Spooky Island Forest",
                "A dense, foggy forest full of mysterious sounds. Scooby-Dooby-Doo, where are you?",
                park,
                usa,
                california,
                "Spooky Island, Crystal Cove, CA",
                PlaceFilter.builder().isNature(true).build(),
                velmaOwner
        );

        // --- Mobile ---

        // The Mystery Machine (mobile + commercial) - owned by Fred
        created += createIfNotExists(
                "mysterymachine",
                "The Mystery Machine",
                "The iconic van! Now offering mystery-solving tours around Crystal Cove.",
                tourService,
                usa,
                california,
                "Crystal Cove, CA",
                PlaceFilter.builder().isCommercial(true).isMobile(true).build(),
                fredOwner
        );

        // --- Public space ---

        // Crystal Cove Town Square (public space) - owned by Fred
        created += createIfNotExists(
                "crystalcovesquare",
                "Crystal Cove Town Square",
                "The heart of Crystal Cove. Where villains are unmasked and mysteries are revealed!",
                publicSquare,
                usa,
                california,
                "Town Square, Crystal Cove, CA",
                PlaceFilter.builder().isPublicSpace(true).build(),
                fredOwner
        );

        // --- Residence ---

        // Rogers Residence (residence) - owned by Shaggy
        created += createIfNotExists(
                "rogersresidence",
                "Rogers Residence",
                "Home sweet home for Shaggy and Scooby. The fridge is always empty.",
                mansion,
                usa,
                california,
                "Elm Street 42, Crystal Cove, CA",
                PlaceFilter.builder().isResidence(true).build(),
                shaggyOwner
        );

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
        if (placeRepository.findByAliasName(aliasName).isPresent()) {
            return 0;
        }
        Place place = createTestPlace(aliasName, name, description, category, country, region, formattedAddress, null, filter, owner);
        logger.info("Created test place: {} with alias @{} in {}", place.getName(), place.getAliasName(), formattedAddress);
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

        return placeRepository.save(place);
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

        return placeRepository.save(place);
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
