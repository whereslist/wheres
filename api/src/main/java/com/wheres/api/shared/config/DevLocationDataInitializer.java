package com.wheres.api.shared.config;

import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import com.wheres.api.region.infrastructure.persistence.RegionEntity;
import com.wheres.api.city.infrastructure.persistence.CityEntity;
import com.wheres.api.city.infrastructure.persistence.SpringDataCityRepository;
import com.wheres.api.street.infrastructure.persistence.SpringDataStreetRepository;
import com.wheres.api.street.infrastructure.persistence.StreetEntity;
import com.wheres.api.timeZone.infrastructure.persistence.SpringDataTimeZoneRepository;
import com.wheres.api.timeZone.infrastructure.persistence.TimeZoneEntity;
import com.wheres.api.address.infrastructure.persistence.SpringDataAddressRepository;
import com.wheres.api.country.infrastructure.persistence.SpringDataCountryRepository;
import com.wheres.api.region.infrastructure.persistence.SpringDataRegionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@Profile("dev")
@Order(1)
public class DevLocationDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevLocationDataInitializer.class);

    private static final BigDecimal CRYSTAL_COVE_LAT = new BigDecimal("33.5669");
    private static final BigDecimal CRYSTAL_COVE_LNG = new BigDecimal("-117.8340");

    private final SpringDataTimeZoneRepository springDataTimeZoneRepository;
    private final SpringDataRegionRepository springDataRegionRepository;
    private final SpringDataCityRepository springDataCityRepository;
    private final SpringDataStreetRepository springDataStreetRepository;
    private final SpringDataAddressRepository springDataAddressRepository;
    private final SpringDataCountryRepository springDataCountryRepository;

    public DevLocationDataInitializer(SpringDataTimeZoneRepository springDataTimeZoneRepository,
                                      SpringDataRegionRepository springDataRegionRepository,
                                      SpringDataCityRepository springDataCityRepository,
                                      SpringDataStreetRepository springDataStreetRepository,
                                      SpringDataAddressRepository springDataAddressRepository,
                                      SpringDataCountryRepository springDataCountryRepository) {
        this.springDataTimeZoneRepository = springDataTimeZoneRepository;
        this.springDataRegionRepository = springDataRegionRepository;
        this.springDataCityRepository = springDataCityRepository;
        this.springDataStreetRepository = springDataStreetRepository;
        this.springDataAddressRepository = springDataAddressRepository;
        this.springDataCountryRepository = springDataCountryRepository;
    }

    @Override
    public void run(String... args) {
        try {
            // ensure timezone
            final String tzId = "America/Los_Angeles";
            TimeZoneEntity tz = springDataTimeZoneRepository.findById(tzId).orElseGet(() -> {
                TimeZoneEntity t = new TimeZoneEntity();
                t.setTimeZone(tzId);
                t.setLatitude(CRYSTAL_COVE_LAT);
                t.setLongitude(CRYSTAL_COVE_LNG);
                t.setCoordinates(CRYSTAL_COVE_LAT.toString() + "," + CRYSTAL_COVE_LNG.toString());
                return springDataTimeZoneRepository.save(t);
            });

            // region must exist (seeded elsewhere)
            RegionEntity region = springDataRegionRepository.findById("US-CA")
                    .orElseThrow(() -> new RuntimeException("Region US-CA not found"));

            // create a crystal cove city if missing
            CityEntity city = springDataCityRepository.findByNameIgnoreCaseAndRegionEntity("Crystal Cove", region)
                    .orElseGet(() -> {
                        CityEntity c = new CityEntity();
                        c.setName("Crystal Cove");
                        c.setRegionEntity(region);
                        c.setTimeZoneEntity(tz);
                        return springDataCityRepository.save(c);
                    });

            // List of formatted addresses/street names used by dev places
            List<String> streetNames = List.of(
                    "Crystal Cove, CA",
                    "Crystal Cove Beach, CA",
                    "Town Square, Crystal Cove, CA",
                    "Elm Street 42, Crystal Cove, CA",
                    "Outskirts of Crystal Cove, CA",
                    "Spooky Island, Crystal Cove, CA"
            );

            for (String streetName : streetNames) {
                var street = springDataStreetRepository.findByNameIgnoreCaseAndCityEntity(streetName, city)
                        .orElseGet(() -> {
                            StreetEntity s = new StreetEntity();
                            s.setName(streetName);
                            s.setCityEntity(city);
                            return springDataStreetRepository.save(s);
                        });

                // create an address for this street if missing
                var existingAddress = springDataAddressRepository.findAll().stream()
                        .filter(a -> streetName.equalsIgnoreCase(a.getFormattedAddress()))
                        .findFirst();
                if (existingAddress.isEmpty()) {
                    CountryEntity country = springDataCountryRepository.findById("USA")
                            .orElseThrow(() -> new RuntimeException("Country USA not found"));
                    AddressEntity addr = new AddressEntity();
                    addr.setCountryEntity(country);
                    addr.setRegionEntity(region);
                    addr.setStreetEntity(street);
                    addr.setLatitude(CRYSTAL_COVE_LAT);
                    addr.setLongitude(CRYSTAL_COVE_LNG);
                    addr.setFormattedAddress(streetName);
                    springDataAddressRepository.save(addr);
                }
            }

            logger.info("DevLocationDataInitializer: ensured timezone/cities/streets/addresses for dev");
        } catch (Exception e) {
            logger.warn("DevLocationDataInitializer failed: {}", e.getMessage());
        }
    }
}
