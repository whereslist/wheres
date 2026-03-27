package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.model.PriceUnit;
import com.wheres.api.product.domain.model.ProductCategory;
import com.wheres.api.product.domain.model.ProductCondition;
import com.wheres.api.product.domain.model.ProductStatus;
import com.wheres.api.product.domain.model.ProductType;
import com.wheres.api.product.domain.repository.ProductRepository;
import com.wheres.api.region.infrastructure.persistence.RegionEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.wheres.api.shared.feature.domain.entity.ContactInfo;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Component
@Profile("dev")
@Order(4)
public class DevProductInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevProductInitializer.class);

    @PersistenceContext
    private EntityManager em;

    private final ProductRepository productRepository;
    private final AccountRepository accountRepository;
    private final PersonRepository personRepository;

    public DevProductInitializer(ProductRepository productRepository,
                                 AccountRepository accountRepository,
                                 PersonRepository personRepository) {
        this.productRepository = productRepository;
        this.accountRepository = accountRepository;
        this.personRepository = personRepository;
    }

    // country / region codes
    private static final String USA = "USA";
    private static final String BRA = "BRA";
    private static final String US_CA = "US-CA";
    private static final String US_NY = "US-NY";
    private static final String BR_SP = "BR-SP";

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Checking test products...");

        Account fredAccount    = accountRepository.findByUsername("fred@mysterymachine.com").orElse(null);
        Account shaggyAccount  = accountRepository.findByUsername("shaggy@mysterymachine.com").orElse(null);
        Account velmaAccount   = accountRepository.findByUsername("velma@mysterymachine.com").orElse(null);
        Account dylanAccount   = accountRepository.findByUsername("bobdylan@greenwich.com").orElse(null);
        Account uriAccount     = accountRepository.findByUsername("uri@levine.vc").orElse(null);
        Account johndoeAccount = accountRepository.findByUsername("johndoe@email.com").orElse(null);

        int created = 0;

        // Fred — mystery investigation gear
        if (fredAccount != null) {
            created += create(fredAccount.getId(),
                    "guitarra-acustica-vintage-fred01",
                    "Vintage Acoustic Guitar",
                    "1970s folk guitar in excellent condition, with original case. Perfect for classic tones.",
                    "Includes original hard case and spare strings. Serial number available on request. Pickup only — no shipping.",
                    new BigDecimal("1200.00"), ProductCondition.USED,
                    USA, US_CA, new BigDecimal("33.5950"), new BigDecimal("-117.8311"), "Crystal Cove, CA, USA",
                    "(949) 555-0101", null, true);

            created += create(fredAccount.getId(),
                    "kit-investigacao-misterio-fred02",
                    "Mystery Investigation Kit",
                    "Professional investigation kit: high-power LED flashlight, magnifying glass, gloves and notebook. Never used.",
                    "Batteries included. Originally purchased for a field expedition that never happened. Selling below cost.",
                    new BigDecimal("350.00"), ProductCondition.NEW,
                    USA, US_CA, new BigDecimal("33.5950"), new BigDecimal("-117.8311"), "Crystal Cove, CA, USA",
                    "(949) 555-0101", null, true);
        }

        // Shaggy — food and kitchen items
        if (shaggyAccount != null) {
            created += create(shaggyAccount.getId(),
                    "sanduicheira-industrial-shag01",
                    "Industrial Sandwich Maker",
                    "Professional sandwich press with capacity for 4 sandwiches simultaneously. Used for 1 year, in great condition.",
                    "Comes with original instruction manual and 2 replacement non-stick plates. Can deliver within Crystal Cove.",
                    new BigDecimal("280.00"), ProductCondition.USED,
                    USA, US_CA, new BigDecimal("33.5950"), new BigDecimal("-117.8311"), "Crystal Cove, CA, USA",
                    "(949) 555-0102", null, true);

            created += create(shaggyAccount.getId(),
                    "colecao-snacks-gourmet-shag02",
                    "Gourmet Snacks Collection",
                    "Batch of artisanal imported snacks — perfect for snack lovers. Price negotiable depending on the lot.",
                    null,
                    null, ProductCondition.NEW,
                    USA, US_CA, new BigDecimal("33.5950"), new BigDecimal("-117.8311"), "Crystal Cove, CA, USA",
                    "(949) 555-0102", null, true);
        }

        // Velma — books and research equipment
        if (velmaAccount != null) {
            created += create(velmaAccount.getId(),
                    "enciclopedia-misteri-velma01",
                    "Mystery Encyclopedia (vol. 1-12)",
                    "Complete 12-volume collection on unresolved supernatural cases. Good condition, small pencil markings.",
                    "Pencil annotations are mine — mostly references and cross-index notes. Volumes 3 and 7 have minor spine wear. Selling because I finally digitized my notes.",
                    new BigDecimal("150.00"), ProductCondition.USED,
                    USA, US_CA, new BigDecimal("33.5950"), new BigDecimal("-117.8311"), "Crystal Cove, CA, USA",
                    null, "velma@mysterymachine.com", true);

            created += create(velmaAccount.getId(),
                    "lupa-profissional-velma02",
                    "Professional 10x Magnifier",
                    "10x magnifier with anti-reflective crystal lens and ergonomic handle. Ideal for examining clues.",
                    null,
                    new BigDecimal("89.00"), ProductCondition.NEW,
                    USA, US_CA, new BigDecimal("33.5950"), new BigDecimal("-117.8311"), "Crystal Cove, CA, USA",
                    null, "velma@mysterymachine.com", true);
        }

        // Bob Dylan — instruments and records
        if (dylanAccount != null) {
            created += create(dylanAccount.getId(),
                    "harmonica-hohner-bd01",
                    "Hohner Special 20 Harmonica",
                    "Diatonic harmonica in C, Special 20 series, lightly used. Great for folk and blues.",
                    "Played maybe 10 hours total. Reed response is still crisp. Comes with original box and belt clip case.",
                    new BigDecimal("180.00"), ProductCondition.USED,
                    USA, US_NY, new BigDecimal("40.7335"), new BigDecimal("-74.0027"), "Greenwich Village, New York, NY, USA",
                    "(212) 555-0111", null, true);

            created += create(dylanAccount.getId(),
                    "coletanea-vinil-folk-bd02",
                    "Folk Vinyl Records Collection",
                    "Lot of 8 vinyl records in excellent condition: Bob Dylan, Joan Baez, Pete Seeger, Woody Guthrie and others. Sold as a complete lot.",
                    "All records are VG+ to NM condition, stored in poly-lined sleeves. No separating the lot — collection price only. Can meet in Greenwich Village for handoff.",
                    new BigDecimal("420.00"), ProductCondition.USED,
                    USA, US_NY, new BigDecimal("40.7335"), new BigDecimal("-74.0027"), "Greenwich Village, New York, NY, USA",
                    "(212) 555-0111", null, false);
        }

        // Uri Levine — tech and books
        if (uriAccount != null) {
            created += create(uriAccount.getId(),
                    "iphone-15-pro-256gb-uri01",
                    "iPhone 15 Pro 256GB",
                    "iPhone 15 Pro titanium black, 256GB, unlocked. Used for 6 months, no scratches, with original box.",
                    "Upgraded to iPhone 16, so selling this. Face ID and all cameras work perfectly. Battery health at 97%. Unlocked for any carrier worldwide.",
                    new BigDecimal("4500.00"), ProductCondition.USED,
                    USA, US_NY, new BigDecimal("40.7128"), new BigDecimal("-74.0060"), "New York, NY, USA",
                    null, "uri@levine.vc", true);

            created += create(uriAccount.getId(),
                    "livro-fall-in-love-problem-uri02",
                    "Book: Fall in Love with the Problem",
                    "Signed copy of Uri Levine's book — ideal for entrepreneurs and startup enthusiasts.",
                    null,
                    new BigDecimal("120.00"), ProductCondition.NEW,
                    USA, US_NY, new BigDecimal("40.7128"), new BigDecimal("-74.0060"), "New York, NY, USA",
                    null, "uri@levine.vc", true);
        }

        // John Doe — generic items
        if (johndoeAccount != null) {
            created += create(johndoeAccount.getId(),
                    "mesa-madeira-macica-jd01",
                    "Solid Wood Dining Table",
                    "Solid wood dining table, seats 6, rustic style. Pickup in Queens.",
                    "Table dimensions: 79in x 35in x 31in. Chairs not included. Minor scuff on one leg — invisible once placed. Buyer must arrange transport.",
                    new BigDecimal("800.00"), ProductCondition.USED,
                    USA, US_NY, new BigDecimal("40.7282"), new BigDecimal("-73.7949"), "Queens, New York, NY, USA",
                    "(718) 555-0001", null, true);
        }

        // Spider-Man / Avengers universe
        Account peterAccount   = accountRepository.findByUsername("peter@dailybugle.com").orElse(null);
        Account tonyAccount    = accountRepository.findByUsername("tony@starkindustries.com").orElse(null);
        Account steveAccount   = accountRepository.findByUsername("steve@avengers.org").orElse(null);

        if (peterAccount != null) {
            created += create(peterAccount.getId(),
                    "webshooter-prototype-pp01",
                    "Web-Shooter Prototype (Non-functional Display)",
                    "3D-printed replica of a web-shooter. For display only — no actual web fluid included. Great for cosplay.",
                    "Designed in Fusion 360, printed in PLA+. Wrist-mounted with magnetic clasp. Perfect fit for medium hands.",
                    new BigDecimal("85.00"), ProductCondition.NEW,
                    USA, US_NY, new BigDecimal("40.7182"), new BigDecimal("-73.8456"), "Forest Hills, Queens, NY, USA",
                    null, "peter@dailybugle.com", true);

            created += create(peterAccount.getId(),
                    "spiderman-photos-pp02",
                    "Exclusive Spider-Man Photos (Digital Bundle)",
                    "High-res action shots of Spider-Man swinging through NYC. 50 photos, no watermarks. Taken from impossible angles.",
                    "Somehow this photographer always gets the best shots. Mysterious. Digital delivery via email within 24h.",
                    new BigDecimal("45.00"), ProductCondition.NEW,
                    USA, US_NY, new BigDecimal("40.7534"), new BigDecimal("-73.9878"), "Midtown, New York, NY, USA",
                    null, "peter@dailybugle.com", true);
        }

        if (tonyAccount != null) {
            created += create(tonyAccount.getId(),
                    "arc-reactor-replica-ts01",
                    "Arc Reactor Desk Lamp (Limited Edition)",
                    "Miniaturized arc reactor replica that doubles as a desk lamp. LED-powered, not plutonium-powered. Probably.",
                    "Officially licensed Stark Industries merch. Aluminum housing, dimmable blue LED. USB-C charging. Proof that Tony Stark has a heart.",
                    new BigDecimal("350.00"), ProductCondition.NEW,
                    USA, US_NY, new BigDecimal("40.7527"), new BigDecimal("-73.9772"), "Midtown Manhattan, New York, NY, USA",
                    null, "tony@starkindustries.com", true);
        }

        if (steveAccount != null) {
            created += create(steveAccount.getId(),
                    "vintage-sketchbook-sr01",
                    "Vintage Sketchbook — 1940s NYC Scenes",
                    "Hand-drawn sketches of 1940s Brooklyn. Pencil on aged paper. One of a kind — from a very old artist.",
                    "Contains 40 pages of original pencil drawings. Subjects include Prospect Park, Coney Island, and various Brooklyn street scenes. Handle with care.",
                    new BigDecimal("200.00"), ProductCondition.USED,
                    USA, US_NY, new BigDecimal("40.6782"), new BigDecimal("-73.9442"), "Brooklyn, New York, NY, USA",
                    null, "steve@avengers.org", false);
        }

        // ——— VEHICLES ———
        if (tonyAccount != null) {
            created += createWithCategory(tonyAccount.getId(),
                    "audi-r8-v10-performance-ts02",
                    "Audi R8 V10 Performance 2024",
                    "Nardo Gray, 620 hp, ceramic brakes, carbon interior. 5,000 km only. Like driving a missile with AC.",
                    "Full dealer maintenance history. Bang & Olufsen sound system. Extended warranty until 2027. Garage-kept at Stark Tower underground parking.",
                    new BigDecimal("185000.00"), ProductCondition.USED,
                    ProductCategory.VEHICLES, ProductType.SALE, PriceUnit.TOTAL,
                    USA, US_NY, new BigDecimal("40.7527"), new BigDecimal("-73.9772"), "Midtown Manhattan, New York, NY, USA",
                    null, "tony@starkindustries.com", true,
                    null, null, 2024, 5000,
                    null, null, null, null);
        }

        if (fredAccount != null) {
            created += createWithCategory(fredAccount.getId(),
                    "mystery-machine-van-fred03",
                    "Mystery Machine Classic Van 1969",
                    "The original Mystery Machine! 1969 custom van, psychedelic paint job, runs great. Perfect for road trips and mystery-solving.",
                    "Engine rebuilt in 2018. New tires last year. Interior has original shag carpet and bench seats. Paint restored to original flower-power scheme. Minor rust on rear wheel wells.",
                    new BigDecimal("32000.00"), ProductCondition.USED,
                    ProductCategory.VEHICLES, ProductType.SALE, PriceUnit.TOTAL,
                    USA, US_CA, new BigDecimal("33.5950"), new BigDecimal("-117.8311"), "Crystal Cove, CA, USA",
                    "(949) 555-0101", null, true,
                    null, null, 1969, 320000,
                    null, null, null, null);
        }

        if (johndoeAccount != null) {
            created += createWithCategory(johndoeAccount.getId(),
                    "honda-civic-exl-jd02",
                    "Honda Civic EXL 2020",
                    "Honda Civic EXL 2.0, automatic, dark gray, single owner. All service done at the official dealer.",
                    "Leather seats, sunroof, multimedia center with Apple CarPlay. Registration current through 2027. No scratches or dents. Runs perfectly.",
                    new BigDecimal("22000.00"), ProductCondition.USED,
                    ProductCategory.VEHICLES, ProductType.SALE, PriceUnit.TOTAL,
                    USA, US_NY, new BigDecimal("40.7282"), new BigDecimal("-73.7949"), "Queens, New York, NY, USA",
                    "(718) 555-0001", null, true,
                    null, null, 2020, 28000,
                    null, null, null, null);
        }

        // ——— REAL ESTATE ———
        if (uriAccount != null) {
            created += createWithCategory(uriAccount.getId(),
                    "studio-furnished-manhattan-uri03",
                    "Luxury Furnished Studio in Manhattan",
                    "Bright studio apartment in Midtown, fully furnished, doorman building. Available for long-term rent.",
                    "15th floor with city view. In-unit washer/dryer. Gym and rooftop access included. 1 block from subway. Utilities not included.",
                    new BigDecimal("3800.00"), ProductCondition.NEW,
                    ProductCategory.REAL_ESTATE, ProductType.RENT, PriceUnit.MONTHLY,
                    USA, US_NY, new BigDecimal("40.7549"), new BigDecimal("-73.9840"), "Midtown, New York, NY, USA",
                    null, "uri@levine.vc", true,
                    1, 55, null, null,
                    1, false, com.wheres.api.product.domain.model.Furnished.FURNISHED, 0);
        }

        if (tonyAccount != null) {
            created += createWithCategory(tonyAccount.getId(),
                    "stark-tower-penthouse-ts03",
                    "Stark Tower Penthouse — 4 Bedrooms",
                    "Top-floor penthouse in Stark Tower. 380 m², floor-to-ceiling windows, private elevator, helipad access. One of a kind.",
                    "Smart home system by JARVIS (sort of). Italian marble floors, chef's kitchen, 3 en-suite bathrooms. HOA includes 24/7 security and concierge. Helipad usage subject to FAA approval.",
                    new BigDecimal("12500000.00"), ProductCondition.NEW,
                    ProductCategory.REAL_ESTATE, ProductType.SALE, PriceUnit.TOTAL,
                    USA, US_NY, new BigDecimal("40.7527"), new BigDecimal("-73.9772"), "Midtown Manhattan, New York, NY, USA",
                    null, "tony@starkindustries.com", true,
                    4, 380, null, null,
                    3, true, com.wheres.api.product.domain.model.Furnished.FURNISHED, 2);
        }

        if (johndoeAccount != null) {
            created += createWithCategory(johndoeAccount.getId(),
                    "apto-2q-pinheiros-jd03",
                    "2-Bedroom Apartment — Jackson Heights",
                    "Updated 2-bedroom apartment, 775 sq ft, 1 parking spot. Steps from the 7 train in Jackson Heights. Pet-friendly.",
                    "Vinyl flooring in bedrooms, tile in living room and kitchen. Built-in closets in all bedrooms. Building amenities include pool, gym, and community room.",
                    new BigDecimal("2400.00"), ProductCondition.USED,
                    ProductCategory.REAL_ESTATE, ProductType.RENT, PriceUnit.MONTHLY,
                    USA, US_NY, new BigDecimal("40.7488"), new BigDecimal("-73.8913"), "Jackson Heights, Queens, NY, USA",
                    "(718) 555-0001", null, true,
                    2, 72, null, null,
                    1, true, com.wheres.api.product.domain.model.Furnished.SEMI_FURNISHED, 1);
        }

        if (created > 0) {
            logger.info("Created {} new test product(s)", created);
        } else {
            logger.info("All test products already exist");
        }
    }

    private int create(UUID ownerAccountId,
                       String slug, String title, String description,
                       String additionalInfo,
                       BigDecimal price, ProductCondition condition,
                       String countryCode, String regionCode,
                       BigDecimal lat, BigDecimal lng, String formattedAddress,
                       String contactPhone, String contactEmail,
                       boolean showSeller) {
        if (productRepository.findBySlug(slug).isPresent()) return 0;

        var personOpt = personRepository.findByAccountId(ownerAccountId);
        if (personOpt.isEmpty()) return 0;
        Alias ownerAlias = personOpt.get().getAlias();
        String ownerAliasName = personOpt.get().getAliasName();

        Address address = createAddress(countryCode, regionCode, lat, lng, formattedAddress);
        ContactInfo contactInfo = new ContactInfo(
                contactPhone != null ? List.of(contactPhone) : List.of(),
                contactEmail != null ? List.of(contactEmail) : List.of());

        Product product = new Product(
                null,
                slug,
                ownerAccountId,
                ownerAlias,
                title,
                description,
                additionalInfo,
                price,
                "USD",
                ProductType.SALE,
                PriceUnit.TOTAL,
                null,
                condition,
                ProductStatus.ACTIVE,
                null,
                address,
                contactInfo,
                showSeller,
                true,
                null,
                null,
                null, 0L, false, null,
                null, null, null, null,
                null, null, null, null
        );

        Product saved = productRepository.save(product);
        java.util.List<String> photoUrls = DevSeedFileHelper.moveAliasFilesToId("products", slug, saved.getId(), "photos");
        if (!photoUrls.isEmpty()) {
            saved.setPhotoUrls(photoUrls);
            productRepository.save(saved);
        }
        logger.info("Created test product: '{}' (@{}) with {} photo(s)", title, ownerAliasName, photoUrls.size());
        return 1;
    }

    private int createWithCategory(UUID ownerAccountId,
                                    String slug, String title, String description,
                                    String additionalInfo,
                                    BigDecimal price, ProductCondition condition,
                                    ProductCategory category, ProductType productType, PriceUnit priceUnit,
                                    String countryCode, String regionCode,
                                    BigDecimal lat, BigDecimal lng, String formattedAddress,
                                    String contactPhone, String contactEmail,
                                    boolean showSeller,
                                    Integer bedrooms, Integer areaM2,
                                    Integer vehicleYear, Integer mileageKm,
                                    Integer bathrooms, Boolean petFriendly,
                                    com.wheres.api.product.domain.model.Furnished furnished,
                                    Integer parkingSpots) {
        if (productRepository.findBySlug(slug).isPresent()) return 0;

        var personOpt = personRepository.findByAccountId(ownerAccountId);
        if (personOpt.isEmpty()) return 0;
        Alias ownerAlias = personOpt.get().getAlias();
        String ownerAliasName = personOpt.get().getAliasName();

        String currency = "BRA".equals(countryCode) ? "BRL" : "USD";
        Address address = createAddress(countryCode, regionCode, lat, lng, formattedAddress);
        ContactInfo contactInfo = new ContactInfo(
                contactPhone != null ? List.of(contactPhone) : List.of(),
                contactEmail != null ? List.of(contactEmail) : List.of());

        Product product = new Product(
                null,
                slug,
                ownerAccountId,
                ownerAlias,
                title,
                description,
                additionalInfo,
                price,
                currency,
                productType,
                priceUnit,
                category,
                condition,
                ProductStatus.ACTIVE,
                null,
                address,
                contactInfo,
                showSeller,
                true,
                null,
                null,
                null, 0L, false, null,
                bedrooms, areaM2, vehicleYear, mileageKm,
                bathrooms, petFriendly, furnished, parkingSpots
        );

        Product saved = productRepository.save(product);
        java.util.List<String> photoUrls = DevSeedFileHelper.moveAliasFilesToId("products", slug, saved.getId(), "photos");
        if (!photoUrls.isEmpty()) {
            saved.setPhotoUrls(photoUrls);
            productRepository.save(saved);
        }
        logger.info("Created test product: '{}' (@{}) [{}] with {} photo(s)", title, ownerAliasName, category, photoUrls.size());
        return 1;
    }

    /**
     * Creates an Address using EntityManager directly, ensuring managed JPA entities
     * are used (same pattern as DevLocationDataInitializer). Returns a minimal domain
     * Address whose ID can be used as an FK reference by ProductMapper.
     */
    private Address createAddress(String countryCode, String regionCode,
                                  BigDecimal lat, BigDecimal lng, String formatted) {
        try {
            CountryEntity country = em.find(CountryEntity.class, countryCode);
            if (country == null) {
                logger.warn("Country '{}' not found — product will have no address", countryCode);
                return null;
            }
            RegionEntity region = regionCode != null ? em.find(RegionEntity.class, regionCode) : null;

            AddressEntity addr = new AddressEntity();
            addr.setCountryEntity(country);
            addr.setRegionEntity(region);
            addr.setLatitude(lat);
            addr.setLongitude(lng);
            addr.setFormattedAddress(formatted);
            em.persist(addr);
            em.flush(); // ensure the ID is assigned before we read it

            return Address.builder()
                    .id(addr.getId())
                    .latitude(lat)
                    .longitude(lng)
                    .formattedAddress(formatted)
                    .build();
        } catch (Exception e) {
            logger.warn("Could not create address for product: {}", e.getMessage());
            return null;
        }
    }
}
