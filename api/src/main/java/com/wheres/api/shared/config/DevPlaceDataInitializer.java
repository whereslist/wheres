package com.wheres.api.shared.config;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.domain.repository.AddressRepository;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.category.domain.repository.CategoryRepository;
import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.country.domain.repository.CountryRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.region.domain.repository.RegionRepository;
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
@Order(2)
public class DevPlaceDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevPlaceDataInitializer.class);

    private static final UUID DETECTIVE_AGENCY_CATEGORY_ID = UUID.fromString("1a2b3c4d-5e6f-7a8b-9c0d-1e2f3a4b5c6d");
    private static final UUID RESTAURANT_CATEGORY_ID = UUID.fromString("2b3c4d5e-6f7a-8b9c-0d1e-2f3a4b5c6d7e");
    private static final UUID MANSION_CATEGORY_ID = UUID.fromString("3c4d5e6f-7a8b-9c0d-1e2f-3a4b5c6d7e8f");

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

    public DevPlaceDataInitializer(PlaceRepository placeRepository,
                                   CategoryRepository categoryRepository,
                                   CountryRepository countryRepository,
                                   RegionRepository regionRepository,
                                   AddressRepository addressRepository) {
        this.placeRepository = placeRepository;
        this.categoryRepository = categoryRepository;
        this.countryRepository = countryRepository;
        this.regionRepository = regionRepository;
        this.addressRepository = addressRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Checking test places...");

        Category detectiveAgency = categoryRepository.findById(DETECTIVE_AGENCY_CATEGORY_ID)
                .orElseThrow(() -> new RuntimeException("Detective Agency category not found"));
        Category restaurant = categoryRepository.findById(RESTAURANT_CATEGORY_ID)
                .orElseThrow(() -> new RuntimeException("Restaurant category not found"));
        Category mansion = categoryRepository.findById(MANSION_CATEGORY_ID)
                .orElseThrow(() -> new RuntimeException("Mansion category not found"));

        Country usa = countryRepository.findByCountryCode(USA_COUNTRY_CODE)
                .orElseThrow(() -> new RuntimeException("USA country not found"));
        Region california = regionRepository.findByRegionCodeAndCountry(CALIFORNIA_REGION_CODE, usa)
                .orElseThrow(() -> new RuntimeException("California region not found"));

        int created = 0;

        // Mystery Inc Headquarters
        created += createIfNotExists(
                "mysteryinc",
                "Mystery Inc.",
                "Where mysteries are solved! Home base of the Scooby-Doo gang.",
                detectiveAgency,
                usa,
                california,
                "Crystal Cove, CA"
        );

        // The Malt Shop - where Shaggy and Scooby eat
        created += createIfNotExists(
                "themaltshop",
                "The Malt Shop",
                "Best milkshakes in town! Shaggy and Scooby's favorite hangout.",
                restaurant,
                usa,
                california,
                "Crystal Cove, CA"
        );

        // Creepy Mansion - a typical Scooby-Doo haunted house
        created += createIfNotExists(
                "creepymansion",
                "Creepy Old Mansion",
                "Rumored to be haunted... but it's probably just Old Man Jenkins.",
                mansion,
                usa,
                california,
                "Outskirts of Crystal Cove, CA"
        );

        // Crystal Cove Museum
        Place museum = createIfNotExistsAndReturn(
                "crystalcovemuseum",
                "Crystal Cove Museum",
                "Home to mysterious artifacts and the occasional villain in disguise.",
                detectiveAgency,
                usa,
                california,
                "Crystal Cove, CA"
        );
        if (museum != null) created++;

        // Scooby Snack Stand - inside the Museum (demonstrates parent-child relationship)
        // This place inherits the address from its parent (Crystal Cove Museum)
        if (museum != null) {
            created += createIfNotExistsWithParent(
                    "scoobyssnackstand",
                    "Scooby's Snack Stand",
                    "Zoinks! Get your Scooby Snacks here! Located inside the Crystal Cove Museum.",
                    restaurant,
                    museum
            );
        }

        if (created > 0) {
            logger.info("Created {} new test place(s)", created);
        } else {
            logger.info("All test places already exist");
        }
    }

    private int createIfNotExists(String aliasName, String name, String description, Category category,
                                   Country country, Region region, String formattedAddress) {
        if (placeRepository.findByAliasName(aliasName).isPresent()) {
            return 0;
        }
        Place place = createTestPlace(aliasName, name, description, category, country, region, formattedAddress, null);
        logger.info("Created test place: {} with alias @{} in {}", place.getName(), place.getAliasName(), formattedAddress);
        return 1;
    }

    private Place createIfNotExistsAndReturn(String aliasName, String name, String description, Category category,
                                              Country country, Region region, String formattedAddress) {
        var existing = placeRepository.findByAliasName(aliasName);
        if (existing.isPresent()) {
            return existing.get();
        }
        Place place = createTestPlace(aliasName, name, description, category, country, region, formattedAddress, null);
        logger.info("Created test place: {} with alias @{} in {}", place.getName(), place.getAliasName(), formattedAddress);
        return place;
    }

    private int createIfNotExistsWithParent(String aliasName, String name, String description, Category category,
                                            Place parentPlace) {
        if (placeRepository.findByAliasName(aliasName).isPresent()) {
            return 0;
        }
        Place place = createTestPlaceWithParent(aliasName, name, description, category, parentPlace);
        logger.info("Created test place: {} with alias @{} inside @{} (inherits address)",
                place.getName(), place.getAliasName(), parentPlace.getAliasName());
        return 1;
    }

    private Place createTestPlace(String aliasName, String name, String description, Category category,
                                  Country country, Region region, String formattedAddress, Place parentPlace) {
        Alias alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.PLACE)
                .build();

        com.wheres.api.shared.feature.domain.entity.Profile profile =
                new com.wheres.api.shared.feature.domain.entity.Profile();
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

        Place place = Place.builder()
                .alias(alias)
                .profile(profile)
                .category(category)
                .address(savedAddress)
                .parentPlace(parentPlace)
                .build();

        return placeRepository.save(place);
    }

    /**
     * Creates a place that inherits its address from a parent place.
     * Useful for places inside other places (e.g., food court in a mall).
     */
    private Place createTestPlaceWithParent(String aliasName, String name, String description,
                                            Category category, Place parentPlace) {
        Alias alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.PLACE)
                .build();

        com.wheres.api.shared.feature.domain.entity.Profile profile =
                new com.wheres.api.shared.feature.domain.entity.Profile();
        profile.setName(name);
        profile.setDescription(description);

        // No address - will inherit from parent
        Place place = Place.builder()
                .alias(alias)
                .profile(profile)
                .category(category)
                .parentPlace(parentPlace)
                .build();

        return placeRepository.save(place);
    }
}
