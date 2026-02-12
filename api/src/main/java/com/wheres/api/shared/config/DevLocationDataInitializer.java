package com.wheres.api.shared.config;

import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.city.infrastructure.persistence.CityEntity;
import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import com.wheres.api.region.infrastructure.persistence.RegionEntity;
import com.wheres.api.street.infrastructure.persistence.StreetEntity;
import com.wheres.api.timeZone.infrastructure.persistence.TimeZoneEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
@Profile("dev")
@Order(1)
public class DevLocationDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevLocationDataInitializer.class);

    private static final BigDecimal CRYSTAL_COVE_LAT = new BigDecimal("33.5669");
    private static final BigDecimal CRYSTAL_COVE_LNG = new BigDecimal("-117.8340");

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void run(String... args) {
        try {
            // 1. Ensure timezone
            final String tzId = "America/Los_Angeles";
            TimeZoneEntity tz = em.find(TimeZoneEntity.class, tzId);
            if (tz == null) {
                tz = new TimeZoneEntity();
                tz.setTimeZone(tzId);
                tz.setLatitude(CRYSTAL_COVE_LAT);
                tz.setLongitude(CRYSTAL_COVE_LNG);
                tz.setCoordinates(CRYSTAL_COVE_LAT + "," + CRYSTAL_COVE_LNG);
                em.persist(tz);
            }

            // 2. Country and region must exist (seeded by SQL scripts)
            CountryEntity country = em.find(CountryEntity.class, "USA");
            if (country == null) throw new RuntimeException("Country USA not found");

            RegionEntity region = em.find(RegionEntity.class, "US-CA");
            if (region == null) throw new RuntimeException("Region US-CA not found");

            // 3. Find or create city
            CityEntity city = findCityByNameAndRegion("Crystal Cove", region);
            if (city == null) {
                city = new CityEntity();
                city.setName("Crystal Cove");
                city.setRegionEntity(region);
                city.setTimeZoneEntity(tz);
                em.persist(city);
            }

            // 4. Create streets and addresses
            List<String> streetNames = List.of(
                    "Crystal Cove, CA",
                    "Crystal Cove Beach, CA",
                    "Town Square, Crystal Cove, CA",
                    "Elm Street 42, Crystal Cove, CA",
                    "Outskirts of Crystal Cove, CA",
                    "Spooky Island, Crystal Cove, CA"
            );

            for (String streetName : streetNames) {
                StreetEntity street = findStreetByNameAndCity(streetName, city);
                if (street == null) {
                    street = new StreetEntity();
                    street.setName(streetName);
                    street.setCityEntity(city);
                    em.persist(street);
                }

                AddressEntity addr = findAddressByFormattedAddress(streetName);
                if (addr == null) {
                    addr = new AddressEntity();
                    addr.setFormattedAddress(streetName);
                    addr.setCountryEntity(country);
                    addr.setRegionEntity(region);
                    addr.setStreetEntity(street);
                    addr.setLatitude(CRYSTAL_COVE_LAT);
                    addr.setLongitude(CRYSTAL_COVE_LNG);
                    em.persist(addr);
                }
            }

            logger.info("DevLocationDataInitializer: ensured timezone/cities/streets/addresses for dev");
        } catch (Exception e) {
            logger.warn("DevLocationDataInitializer failed: {}", e.getMessage(), e);
        }
    }

    private CityEntity findCityByNameAndRegion(String name, RegionEntity region) {
        return em.createQuery(
                        "SELECT c FROM CityEntity c WHERE LOWER(c.name) = LOWER(:name) AND c.regionEntity = :region",
                        CityEntity.class)
                .setParameter("name", name)
                .setParameter("region", region)
                .getResultStream().findFirst().orElse(null);
    }

    private StreetEntity findStreetByNameAndCity(String name, CityEntity city) {
        return em.createQuery(
                        "SELECT s FROM StreetEntity s WHERE LOWER(s.name) = LOWER(:name) AND s.cityEntity = :city",
                        StreetEntity.class)
                .setParameter("name", name)
                .setParameter("city", city)
                .getResultStream().findFirst().orElse(null);
    }

    private AddressEntity findAddressByFormattedAddress(String formattedAddress) {
        return em.createQuery(
                        "SELECT a FROM AddressEntity a WHERE LOWER(a.formattedAddress) = LOWER(:addr)",
                        AddressEntity.class)
                .setParameter("addr", formattedAddress)
                .getResultStream().findFirst().orElse(null);
    }
}
