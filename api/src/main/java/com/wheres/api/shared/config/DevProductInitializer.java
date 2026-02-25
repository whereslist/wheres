package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.model.ProductCondition;
import com.wheres.api.product.domain.model.ProductStatus;
import com.wheres.api.product.domain.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
@Order(4)
public class DevProductInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevProductInitializer.class);

    private final ProductRepository productRepository;
    private final AccountRepository accountRepository;

    public DevProductInitializer(ProductRepository productRepository,
                                 AccountRepository accountRepository) {
        this.productRepository = productRepository;
        this.accountRepository = accountRepository;
    }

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
            created += create(fredAccount.getId(), "fred",
                    "guitarra-acustica-vintage-fred01",
                    "Vintage Acoustic Guitar",
                    "1970s folk guitar in excellent condition, with original case. Perfect for classic tones.",
                    new BigDecimal("1200.00"), ProductCondition.USED,
                    "Crystal Cove, CA", "(11) 98765-0001", null, true);

            created += create(fredAccount.getId(), "fred",
                    "kit-investigacao-misterio-fred02",
                    "Mystery Investigation Kit",
                    "Professional investigation kit: high-power LED flashlight, magnifying glass, gloves and notebook. Never used.",
                    new BigDecimal("350.00"), ProductCondition.NEW,
                    "Crystal Cove, CA", "(11) 98765-0001", null, true);
        }

        // Shaggy — food and kitchen items
        if (shaggyAccount != null) {
            created += create(shaggyAccount.getId(), "shaggy",
                    "sanduicheira-industrial-shag01",
                    "Industrial Sandwich Maker",
                    "Professional sandwich press with capacity for 4 sandwiches simultaneously. Used for 1 year, in great condition.",
                    new BigDecimal("280.00"), ProductCondition.USED,
                    "Crystal Cove, CA", "(11) 98765-0002", null, true);

            created += create(shaggyAccount.getId(), "shaggy",
                    "colecao-snacks-gourmet-shag02",
                    "Gourmet Snacks Collection",
                    "Batch of artisanal imported snacks — perfect for snack lovers. Price negotiable depending on the lot.",
                    null, ProductCondition.NEW,
                    "Crystal Cove, CA", "(11) 98765-0002", null, true);
        }

        // Velma — books and research equipment
        if (velmaAccount != null) {
            created += create(velmaAccount.getId(), "velma",
                    "enciclopedia-misteri-velma01",
                    "Mystery Encyclopedia (vol. 1-12)",
                    "Complete 12-volume collection on unresolved supernatural cases. Good condition, small pencil markings.",
                    new BigDecimal("150.00"), ProductCondition.USED,
                    "Crystal Cove, CA", null, "velma@mysterymachine.com", true);

            created += create(velmaAccount.getId(), "velma",
                    "lupa-profissional-velma02",
                    "Professional 10x Magnifier",
                    "10x magnifier with anti-reflective crystal lens and ergonomic handle. Ideal for examining clues.",
                    new BigDecimal("89.00"), ProductCondition.NEW,
                    "Crystal Cove, CA", null, "velma@mysterymachine.com", true);
        }

        // Bob Dylan — instruments and records
        if (dylanAccount != null) {
            created += create(dylanAccount.getId(), "bobdylan",
                    "harmonica-hohner-bd01",
                    "Hohner Special 20 Harmonica",
                    "Diatonic harmonica in C, Special 20 series, lightly used. Great for folk and blues.",
                    new BigDecimal("180.00"), ProductCondition.USED,
                    "Greenwich Village, New York", "(21) 98800-1111", null, true);

            created += create(dylanAccount.getId(), "bobdylan",
                    "coletanea-vinil-folk-bd02",
                    "Folk Vinyl Records Collection",
                    "Lot of 8 vinyl records in excellent condition: Bob Dylan, Joan Baez, Pete Seeger, Woody Guthrie and others. Sold as a complete lot.",
                    new BigDecimal("420.00"), ProductCondition.USED,
                    "Greenwich Village, New York", "(21) 98800-1111", null, false);
        }

        // Uri Levine — tech and books
        if (uriAccount != null) {
            created += create(uriAccount.getId(), "urilevine",
                    "iphone-15-pro-256gb-uri01",
                    "iPhone 15 Pro 256GB",
                    "iPhone 15 Pro titanium black, 256GB, unlocked. Used for 6 months, no scratches, with original box.",
                    new BigDecimal("4500.00"), ProductCondition.USED,
                    "New York, NY", null, "uri@levine.vc", true);

            created += create(uriAccount.getId(), "urilevine",
                    "livro-fall-in-love-problem-uri02",
                    "Book: Fall in Love with the Problem",
                    "Signed copy of Uri Levine's book — ideal for entrepreneurs and startup enthusiasts.",
                    new BigDecimal("120.00"), ProductCondition.NEW,
                    "New York, NY", null, "uri@levine.vc", true);
        }

        // John Doe — generic items
        if (johndoeAccount != null) {
            created += create(johndoeAccount.getId(), "johndoe",
                    "mesa-madeira-macica-jd01",
                    "Solid Wood Dining Table",
                    "Solid wood dining table, seats 6, rustic style. Pickup in south São Paulo.",
                    new BigDecimal("900.00"), ProductCondition.USED,
                    "São Paulo, SP", "(11) 99000-0001", null, true);
        }

        if (created > 0) {
            logger.info("Created {} new test product(s)", created);
        } else {
            logger.info("All test products already exist");
        }
    }

    private int create(UUID ownerAccountId, String ownerAliasName,
                       String slug, String title, String description,
                       BigDecimal price, ProductCondition condition,
                       String locationLabel, String contactPhone, String contactEmail,
                       boolean showSeller) {
        if (productRepository.findBySlug(slug).isPresent()) return 0;

        // Create product (id will be assigned by persistence)
        Product product = new Product(
                null,
                slug,
                ownerAccountId,
                ownerAliasName,
                title,
                description,
                price,
                "BRL",
                condition,
                ProductStatus.ACTIVE,
                locationLabel,
                contactPhone,
                contactEmail,
                showSeller,
                true,
                null,
                null
        );

        Product saved = productRepository.save(product);
        // Move any seeded files from aliasName -> generated id and collect photo paths
        java.util.List<String> photoUrls = DevSeedFileHelper.moveAliasFilesToId("products", ownerAliasName, saved.getId(), "photos");
        if (!photoUrls.isEmpty()) {
            saved.setPhotoUrls(photoUrls);
            productRepository.save(saved);
        }
        logger.info("Created test product: '{}' (@{}) with {} photo(s)", title, ownerAliasName, photoUrls.size());
        return 1;
    }
}
