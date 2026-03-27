package com.wheres.api.shared.config;

import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.serviceProviderDocument.application.usecase.IndexServiceProviderUseCase;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.serviceProvider.infrastructure.persistence.ServiceProviderEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.ContactInfoEntity;
import com.wheres.api.serviceProvider.infrastructure.persistence.ServiceProviderPhotoEntity;
import com.wheres.api.serviceProvider.infrastructure.persistence.SpringDataServiceProviderRepository;
import com.wheres.api.address.domain.repository.AddressRepository;
import com.wheres.api.country.domain.repository.CountryRepository;
import com.wheres.api.region.domain.repository.RegionRepository;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.address.infrastructure.mapper.AddressMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.UUID;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import java.util.Currency;

@Component
@Profile("dev")
@Order(6)
public class DevServiceProviderDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevServiceProviderDataInitializer.class);


    private final AccountRepository accountRepository;
    private final SpringDataServiceProviderRepository springDataServiceProviderRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final IndexServiceProviderUseCase indexServiceProviderUseCase;
    private final AddressRepository addressRepository;
    private final CountryRepository countryRepository;
    private final RegionRepository regionRepository;
    private final AddressMapper addressMapper;

    public DevServiceProviderDataInitializer(
            AccountRepository accountRepository,
            SpringDataServiceProviderRepository springDataServiceProviderRepository,
            ServiceProviderRepository serviceProviderRepository,
            IndexServiceProviderUseCase indexServiceProviderUseCase,
            AddressRepository addressRepository,
            CountryRepository countryRepository,
            RegionRepository regionRepository,
            AddressMapper addressMapper) {
        this.accountRepository = accountRepository;
        this.springDataServiceProviderRepository = springDataServiceProviderRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.indexServiceProviderUseCase = indexServiceProviderUseCase;
        this.addressRepository = addressRepository;
        this.countryRepository = countryRepository;
        this.regionRepository = regionRepository;
        this.addressMapper = addressMapper;
    }

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Seeding service provider profiles...");

        int created = 0;

        Map<String, String> johndoeLinks = new LinkedHashMap<>();
        johndoeLinks.put("LinkedIn", "https://linkedin.com/in/johndoe-pro");
        johndoeLinks.put("WhatsApp", "https://wa.me/12125550001");
        created += createIfNotExists(
            "johndoe@email.com",
            "johndoe-pro",
            "John Doe — Handyman",
            "General repairs, plumbing, and residential electrical work. Over 10 years of experience serving homes and small businesses in New York.",
            List.of("10 years of experience", "Own equipment", "Free estimates", "Available on weekends"),
            List.of("English"),
            "Available Monday to Saturday, flexible hours.",
            "I respond within 24 hours.",
            List.of("+1 212-555-0001"),
            List.of("johndoe@email.com"),
            null,
            null,
            "Certified plumber and licensed electrician. Specialties include bathroom renovations, kitchen fittings, and full electrical rewiring. All work guaranteed for 12 months.",
            "USA",
            "US-NY",
            new java.math.BigDecimal("40.7282"),
            new java.math.BigDecimal("-73.7949"),
            "Queens, New York, NY, USA",
            10,
            johndoeLinks
        );

        Map<String, String> shaggyLinks = new LinkedHashMap<>();
        shaggyLinks.put("Instagram", "https://instagram.com/shaggy_petcare");
        shaggyLinks.put("WhatsApp", "https://wa.me/15550100");
        created += createIfNotExists(
            "shaggy@mysterymachine.com",
            "shaggy-groomer",
            "Shaggy Pet Care",
            "Bathing, grooming, and complete care for your best friend. Specialists in large dogs and anxious animals.",
            List.of("Specialist in large dogs", "Home visits", "Pet-friendly", "15 years with animals"),
            List.of("English"),
            "Home visits available, morning hours.",
            "I respond within 12 hours.",
            List.of("+1 555-0100"),
            List.of("shaggy@mysterymachine.com"),
            null,
            null,
            "Former animal shelter volunteer with 15 years of hands-on experience. Trained in anxiety-free grooming techniques. Every session ends with a Scooby Snack — for the dog, not the owner.",
            "USA",
            "US-CA",
            new java.math.BigDecimal("33.5690"),
            new java.math.BigDecimal("-117.8240"),
            "Crystal Cove, CA, USA",
            15,
            shaggyLinks
        );

        Map<String, String> velmaLinks = new LinkedHashMap<>();
        velmaLinks.put("LinkedIn", "https://linkedin.com/in/velma-tech");
        velmaLinks.put("GitHub", "https://github.com/velmatech");
        velmaLinks.put("Website", "https://velmatech.consulting");
        created += createIfNotExists(
            "velma@mysterymachine.com",
            "velma-tech",
            "Velma Tech Consulting",
            "Technical support, networking, and information security consulting for small businesses and individuals.",
            List.of("Certified in cybersecurity", "Remote or on-site support", "Speak English", "Formatting included"),
            List.of("Portuguese", "English"),
            "Remote and on-site service.",
            "I respond within 6 hours.",
            List.of("+1 415-555-0123"),
            List.of("velma@mysterymachine.com"),
            null,
            null,
            "CompTIA Security+ and CEH certified. Specialties include network setup, malware removal, data recovery, and cybersecurity audits. Serving micro and small businesses since 2016.",
            "USA",
            "US-CA",
            new java.math.BigDecimal("33.5658"),
            new java.math.BigDecimal("-117.8258"),
            "Crystal Cove, CA, USA",
            8,
            velmaLinks
        );

        logger.info("ServiceProvider profiles seeded: {} created.", created);
    }

    private int createIfNotExists(String email, String aliasName, String name, String description,
                                   List<String> tags,
                                   List<String> languages,
                                   String availabilityNote,
                                   String responseTimeNote,
                                   List<String> contactPhones,
                                   List<String> contactEmails,
                                   List<String> galleryUrls,
                                   String photoUrl,
                                   String about,
                                   String countryCode,
                                   String regionCode,
                                   java.math.BigDecimal latitude,
                                   java.math.BigDecimal longitude,
                                   String formattedAddress,
                                   Integer experienceYears,
                                   Map<String, String> socialLinks) {
        if (springDataServiceProviderRepository.existsByAliasName(aliasName)) {
            return 0;
        }

        UUID accountId = accountRepository.findByUsername(email)
                .map(a -> a.getId())
                .orElse(null);

        if (accountId == null) {
            logger.warn("Account not found for email: {}. Skipping service provider profile '{}'.", email, aliasName);
            return 0;
        }

        if (springDataServiceProviderRepository.existsByOwnerAccountId(accountId)) {
            logger.info("ServiceProvider profile already exists for account {}. Skipping.", email);
            return 0;
        }


        AliasEntity alias = new AliasEntity();
        alias.setAliasName(aliasName);
        alias.setAliasType(AliasType.SERVICE_PROVIDER);

        // Seed gallery images
        List<String> seededPortfolio = DevSeedFileHelper.moveAliasFilesToId("service_providers", aliasName, accountId, "gallery");
        List<String> finalPortfolio = (seededPortfolio != null && !seededPortfolio.isEmpty()) ? seededPortfolio : (galleryUrls != null ? galleryUrls : List.of());

        // Seed profile photo
        List<String> seededProfilePhotos = DevSeedFileHelper.moveAliasFilesToId("service_providers", aliasName, accountId, "profile-photos");
        String finalPhotoUrl = (seededProfilePhotos != null && !seededProfilePhotos.isEmpty()) ? seededProfilePhotos.get(0) : photoUrl;


        // Address creation (required)
        Country country = countryRepository.findByCountryCode(countryCode)
            .orElseThrow(() -> new RuntimeException("Country not found: " + countryCode));
        Region region = regionRepository.findByRegionCodeAndCountry(regionCode, country)
            .orElseThrow(() -> new RuntimeException("Region not found: " + regionCode + " for country " + countryCode));
        Address address = Address.builder()
            .country(country)
            .region(region)
            .latitude(latitude)
            .longitude(longitude)
            .formattedAddress(formattedAddress)
            .build();
        Address savedAddress = addressRepository.save(address);

        ServiceProviderEntity entity = new ServiceProviderEntity();
        entity.setOwnerAccountId(accountId);
        entity.setAliasEntity(alias);
        entity.getProfile().setName(name);
        entity.getProfile().setDescription(description);
        entity.setTags(tags);
        entity.setLanguages(languages);
        entity.setAvailabilityNote(availabilityNote);
        entity.setResponseTimeNote(responseTimeNote);
        ContactInfoEntity contactInfo = new ContactInfoEntity();
        contactInfo.setPhoneValues(contactPhones);
        contactInfo.setEmailValues(contactEmails);
        entity.setContactInfo(contactInfo);
        List<ServiceProviderPhotoEntity> galleryEntities = new ArrayList<>();
        for (int i = 0; i < finalPortfolio.size(); i++) {
            ServiceProviderPhotoEntity photo = new ServiceProviderPhotoEntity();
            photo.setServiceProvider(entity);
            photo.setUrl(finalPortfolio.get(i));
            photo.setDisplayOrder(i);
            galleryEntities.add(photo);
        }
        entity.setGallery(galleryEntities);
        entity.getProfile().setPhotoUrl(finalPhotoUrl);
        entity.setAbout(about);
        entity.setExperienceYears(experienceYears);
        if (socialLinks != null) entity.setSocialLinks(new LinkedHashMap<>(socialLinks));
        entity.setAddressEntity(addressMapper.toEntity(savedAddress));

        // Set realistic starting prices for each profile
        if (aliasName.equals("johndoe-pro")) {
            entity.setStartingPrice(new PriceEmbeddable(new java.math.BigDecimal("120.00"), java.util.Locale.US));
        } else if (aliasName.equals("shaggy-groomer")) {
            entity.setStartingPrice(new PriceEmbeddable(new java.math.BigDecimal("80.00"), java.util.Locale.US));
        } else if (aliasName.equals("velma-tech")) {
            entity.setStartingPrice(new PriceEmbeddable(new java.math.BigDecimal("200.00"), java.util.Locale.US));
        }

        springDataServiceProviderRepository.save(entity);
        logger.info("Created service provider profile '{}'.", aliasName);

        // Index immediately so ES is up-to-date without waiting for bulk sync
        serviceProviderRepository.findByAliasName(aliasName)
                .ifPresent(indexServiceProviderUseCase::execute);

        return 1;
    }
}
