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
                    "Guitarra Acústica Vintage",
                    "Violão folk dos anos 70, excelente estado, com case original. Perfeita para quem curte um som clássico.",
                    new BigDecimal("1200.00"), ProductCondition.USED,
                    "Crystal Cove, CA", "(11) 98765-0001", null, true);

            created += create(fredAccount.getId(), "fred",
                    "kit-investigacao-misterio-fred02",
                    "Kit Investigação Mistério",
                    "Kit profissional de investigação: lanterna LED de alta potência, lupa, luvas e caderno de anotações. Nunca usado.",
                    new BigDecimal("350.00"), ProductCondition.NEW,
                    "Crystal Cove, CA", "(11) 98765-0001", null, true);
        }

        // Shaggy — food and kitchen items
        if (shaggyAccount != null) {
            created += create(shaggyAccount.getId(), "shaggy",
                    "sanduicheira-industrial-shag01",
                    "Sanduicheira Industrial",
                    "Sanduicheira profissional com capacidade para 4 sanduíches simultâneos. Usada por 1 ano, em ótimo estado.",
                    new BigDecimal("280.00"), ProductCondition.USED,
                    "Crystal Cove, CA", "(11) 98765-0002", null, true);

            created += create(shaggyAccount.getId(), "shaggy",
                    "colecao-snacks-gourmet-shag02",
                    "Coleção de Snacks Gourmet",
                    "Lote de snacks artesanais importados — perfeito para quem aprecia os melhores petiscos. Preço a combinar conforme o lote.",
                    null, ProductCondition.NEW,
                    "Crystal Cove, CA", "(11) 98765-0002", null, true);
        }

        // Velma — books and research equipment
        if (velmaAccount != null) {
            created += create(velmaAccount.getId(), "velma",
                    "enciclopedia-misteri-velma01",
                    "Enciclopédia do Mistério (vol. 1-12)",
                    "Coleção completa em 12 volumes sobre casos sobrenaturais não resolvidos. Ótimo estado, pequenas marcações a lápis.",
                    new BigDecimal("150.00"), ProductCondition.USED,
                    "Crystal Cove, CA", null, "velma@mysterymachine.com", true);

            created += create(velmaAccount.getId(), "velma",
                    "lupa-profissional-velma02",
                    "Lupa Profissional 10x",
                    "Lupa com aumento 10x, lente de cristal óptico anti-reflexo, cabo ergonômico. Ideal para análise de pistas.",
                    new BigDecimal("89.00"), ProductCondition.NEW,
                    "Crystal Cove, CA", null, "velma@mysterymachine.com", true);
        }

        // Bob Dylan — instruments and records
        if (dylanAccount != null) {
            created += create(dylanAccount.getId(), "bobdylan",
                    "harmonica-hohner-bd01",
                    "Harmônica Hohner Special 20",
                    "Harmônica diatônica em C, série Special 20, pouco usada. Perfeita para folk e blues.",
                    new BigDecimal("180.00"), ProductCondition.USED,
                    "Greenwich Village, New York", "(21) 98800-1111", null, true);

            created += create(dylanAccount.getId(), "bobdylan",
                    "coletanea-vinil-folk-bd02",
                    "Coletânea de Discos de Vinil Folk",
                    "Lote com 8 discos de vinil em excelente estado: Bob Dylan, Joan Baez, Pete Seeger, Woody Guthrie e outros. Venda do lote completo.",
                    new BigDecimal("420.00"), ProductCondition.USED,
                    "Greenwich Village, New York", "(21) 98800-1111", null, false);
        }

        // Uri Levine — tech and books
        if (uriAccount != null) {
            created += create(uriAccount.getId(), "uriilevine",
                    "iphone-15-pro-256gb-uri01",
                    "iPhone 15 Pro 256GB",
                    "iPhone 15 Pro titânio preto, 256GB, desbloqueado. Usado por 6 meses, sem arranhões, com caixa original.",
                    new BigDecimal("4500.00"), ProductCondition.USED,
                    "New York, NY", null, "uri@levine.vc", true);

            created += create(uriAccount.getId(), "uriilevine",
                    "livro-fall-in-love-problem-uri02",
                    "Livro: Fall in Love with the Problem",
                    "Exemplar autografado do livro de Uri Levine, fundador do Waze. Ideal para empreendedores e entusiastas de startups.",
                    new BigDecimal("120.00"), ProductCondition.NEW,
                    "New York, NY", null, "uri@levine.vc", true);
        }

        // John Doe — generic items
        if (johndoeAccount != null) {
            created += create(johndoeAccount.getId(), "johndoe",
                    "mesa-madeira-macica-jd01",
                    "Mesa de Madeira Maciça",
                    "Mesa de jantar em madeira maciça, 6 lugares, estilo rústico. Retire na zona sul de São Paulo.",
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
                List.of(),
                null
        );
        productRepository.save(product);
        logger.info("Created test product: '{}' (@{})", title, ownerAliasName);
        return 1;
    }
}
