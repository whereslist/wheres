package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.domain.repository.AddressRepository;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.country.domain.repository.CountryRepository;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.model.PriceUnit;
import com.wheres.api.product.domain.model.ProductCondition;
import com.wheres.api.product.domain.model.ProductStatus;
import com.wheres.api.product.domain.model.ProductType;
import com.wheres.api.product.domain.repository.ProductRepository;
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
@Order(4)
public class DevProductInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevProductInitializer.class);

    private final ProductRepository productRepository;
    private final AccountRepository accountRepository;
    private final PersonRepository personRepository;
    private final CountryRepository countryRepository;
    private final RegionRepository regionRepository;
    private final AddressRepository addressRepository;

    public DevProductInitializer(ProductRepository productRepository,
                                 AccountRepository accountRepository,
                                 PersonRepository personRepository,
                                 CountryRepository countryRepository,
                                 RegionRepository regionRepository,
                                 AddressRepository addressRepository) {
        this.productRepository = productRepository;
        this.accountRepository = accountRepository;
        this.personRepository = personRepository;
        this.countryRepository = countryRepository;
        this.regionRepository = regionRepository;
        this.addressRepository = addressRepository;
    }

    // Reusable address DTOs
    private static final NewAddressDTO CRYSTAL_COVE_CA = new NewAddressDTO(
            "USA", new BigDecimal("33.5950"), new BigDecimal("-117.8311"),
            "US-CA", null, null, "Crystal Cove", null, null, null,
            "Crystal Cove, CA, USA", null, null);

    private static final NewAddressDTO GREENWICH_VILLAGE_NY = new NewAddressDTO(
            "USA", new BigDecimal("40.7335"), new BigDecimal("-74.0027"),
            "US-NY", null, "Greenwich Village", "New York", null, null, null,
            "Greenwich Village, New York, NY, USA", null, null);

    private static final NewAddressDTO NEW_YORK_NY = new NewAddressDTO(
            "USA", new BigDecimal("40.7128"), new BigDecimal("-74.0060"),
            "US-NY", null, null, "New York", null, null, null,
            "New York, NY, USA", null, null);

    private static final NewAddressDTO SAO_PAULO_SP = new NewAddressDTO(
            "BRA", new BigDecimal("-23.5505"), new BigDecimal("-46.6333"),
            "BR-SP", null, null, "São Paulo", null, null, null,
            "São Paulo, SP, Brasil", null, null);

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
                    CRYSTAL_COVE_CA, "(11) 98765-0001", null, true);

            created += create(fredAccount.getId(),
                    "kit-investigacao-misterio-fred02",
                    "Mystery Investigation Kit",
                    "Professional investigation kit: high-power LED flashlight, magnifying glass, gloves and notebook. Never used.",
                    "Batteries included. Originally purchased for a field expedition that never happened. Selling below cost.",
                    new BigDecimal("350.00"), ProductCondition.NEW,
                    CRYSTAL_COVE_CA, "(11) 98765-0001", null, true);
        }

        // Shaggy — food and kitchen items
        if (shaggyAccount != null) {
            created += create(shaggyAccount.getId(),
                    "sanduicheira-industrial-shag01",
                    "Industrial Sandwich Maker",
                    "Professional sandwich press with capacity for 4 sandwiches simultaneously. Used for 1 year, in great condition.",
                    "Comes with original instruction manual and 2 replacement non-stick plates. Can deliver within Crystal Cove.",
                    new BigDecimal("280.00"), ProductCondition.USED,
                    CRYSTAL_COVE_CA, "(11) 98765-0002", null, true);

            created += create(shaggyAccount.getId(),
                    "colecao-snacks-gourmet-shag02",
                    "Gourmet Snacks Collection",
                    "Batch of artisanal imported snacks — perfect for snack lovers. Price negotiable depending on the lot.",
                    null,
                    null, ProductCondition.NEW,
                    CRYSTAL_COVE_CA, "(11) 98765-0002", null, true);
        }

        // Velma — books and research equipment
        if (velmaAccount != null) {
            created += create(velmaAccount.getId(),
                    "enciclopedia-misteri-velma01",
                    "Mystery Encyclopedia (vol. 1-12)",
                    "Complete 12-volume collection on unresolved supernatural cases. Good condition, small pencil markings.",
                    "Pencil annotations are mine — mostly references and cross-index notes. Volumes 3 and 7 have minor spine wear. Selling because I finally digitized my notes.",
                    new BigDecimal("150.00"), ProductCondition.USED,
                    CRYSTAL_COVE_CA, null, "velma@mysterymachine.com", true);

            created += create(velmaAccount.getId(),
                    "lupa-profissional-velma02",
                    "Professional 10x Magnifier",
                    "10x magnifier with anti-reflective crystal lens and ergonomic handle. Ideal for examining clues.",
                    null,
                    new BigDecimal("89.00"), ProductCondition.NEW,
                    CRYSTAL_COVE_CA, null, "velma@mysterymachine.com", true);
        }

        // Bob Dylan — instruments and records
        if (dylanAccount != null) {
            created += create(dylanAccount.getId(),
                    "harmonica-hohner-bd01",
                    "Hohner Special 20 Harmonica",
                    "Diatonic harmonica in C, Special 20 series, lightly used. Great for folk and blues.",
                    "Played maybe 10 hours total. Reed response is still crisp. Comes with original box and belt clip case.",
                    new BigDecimal("180.00"), ProductCondition.USED,
                    GREENWICH_VILLAGE_NY, "(21) 98800-1111", null, true);

            created += create(dylanAccount.getId(),
                    "coletanea-vinil-folk-bd02",
                    "Folk Vinyl Records Collection",
                    "Lot of 8 vinyl records in excellent condition: Bob Dylan, Joan Baez, Pete Seeger, Woody Guthrie and others. Sold as a complete lot.",
                    "All records are VG+ to NM condition, stored in poly-lined sleeves. No separating the lot — collection price only. Can meet in Greenwich Village for handoff.",
                    new BigDecimal("420.00"), ProductCondition.USED,
                    GREENWICH_VILLAGE_NY, "(21) 98800-1111", null, false);
        }

        // Uri Levine — tech and books
        if (uriAccount != null) {
            created += create(uriAccount.getId(),
                    "iphone-15-pro-256gb-uri01",
                    "iPhone 15 Pro 256GB",
                    "iPhone 15 Pro titanium black, 256GB, unlocked. Used for 6 months, no scratches, with original box.",
                    "Upgraded to iPhone 16, so selling this. Face ID and all cameras work perfectly. Battery health at 97%. Unlocked for any carrier worldwide.",
                    new BigDecimal("4500.00"), ProductCondition.USED,
                    NEW_YORK_NY, null, "uri@levine.vc", true);

            created += create(uriAccount.getId(),
                    "livro-fall-in-love-problem-uri02",
                    "Book: Fall in Love with the Problem",
                    "Signed copy of Uri Levine's book — ideal for entrepreneurs and startup enthusiasts.",
                    null,
                    new BigDecimal("120.00"), ProductCondition.NEW,
                    NEW_YORK_NY, null, "uri@levine.vc", true);
        }

        // John Doe — generic items
        if (johndoeAccount != null) {
            created += create(johndoeAccount.getId(),
                    "mesa-madeira-macica-jd01",
                    "Solid Wood Dining Table",
                    "Solid wood dining table, seats 6, rustic style. Pickup in south São Paulo.",
                    "Table dimensions: 200cm x 90cm x 78cm. Chairs not included. Minor scuff on one leg — invisible once placed. Buyer must arrange transport.",
                    new BigDecimal("900.00"), ProductCondition.USED,
                    SAO_PAULO_SP, "(11) 99000-0001", null, true);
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
                       NewAddressDTO addressDTO, String contactPhone, String contactEmail,
                       boolean showSeller) {
        if (productRepository.findBySlug(slug).isPresent()) return 0;

        var personOpt = personRepository.findByAccountId(ownerAccountId);
        if (personOpt.isEmpty()) return 0;
        Alias ownerAlias = personOpt.get().getAlias();
        String ownerAliasName = personOpt.get().getAliasName();

        Address address = createAddress(addressDTO);

        Product product = new Product(
                null,
                slug,
                ownerAccountId,
                ownerAlias,
                title,
                description,
                additionalInfo,
                price,
                "BRL",
                ProductType.SALE,
                PriceUnit.TOTAL,
                condition,
                ProductStatus.ACTIVE,
                null,
                address,
                contactPhone,
                contactEmail,
                showSeller,
                true,
                null,
                null,
                null, 0L, false, null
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

    private Address createAddress(NewAddressDTO dto) {
        try {
            var country = countryRepository.findByCountryCode(dto.countryCode()).orElse(null);
            if (country == null) return null;
            var region = dto.regionCode() != null
                    ? regionRepository.findByRegionCodeAndCountry(dto.regionCode(), country).orElse(null)
                    : null;
            return addressRepository.save(Address.builder()
                    .country(country).region(region)
                    .latitude(dto.latitude()).longitude(dto.longitude())
                    .formattedAddress(dto.formattedAddress())
                    .build());
        } catch (Exception e) {
            logger.warn("Could not create address: {}", e.getMessage());
            return null;
        }
    }
}
