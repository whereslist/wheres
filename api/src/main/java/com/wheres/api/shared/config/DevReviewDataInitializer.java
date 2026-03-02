package com.wheres.api.shared.config;

import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.event.ServiceSavedEvent;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import com.wheres.api.shared.enumerator.PriceRange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;

@Component
@Profile("dev")
@Order(6)
public class DevReviewDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevReviewDataInitializer.class);

    private final PersonRepository personRepository;
    private final PlaceRepository placeRepository;
    private final ServiceRepository serviceRepository;
    private final ApplicationEventPublisher eventPublisher;

    public DevReviewDataInitializer(PersonRepository personRepository,
                                    PlaceRepository placeRepository,
                                    ServiceRepository serviceRepository,
                                    ApplicationEventPublisher eventPublisher) {
        this.personRepository = personRepository;
        this.placeRepository = placeRepository;
        this.serviceRepository = serviceRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Checking test reviews...");

        var fred = personRepository.findIdByAliasName("fred") // try id-fast lookup
                .flatMap(personRepository::findById)
                .orElseGet(() -> personRepository.findByAliasName("fred").orElse(null));
        var velma = personRepository.findByAliasName("velma").orElse(null);
        var shaggy = personRepository.findByAliasName("shaggy").orElse(null);

        if (fred == null && velma == null && shaggy == null) {
            logger.warn("No test persons found. Skipping review creation.");
            return;
        }

        Place maltShop = placeRepository.findByAliasName("themaltshop").orElse(null);
        Place mansion = placeRepository.findByAliasName("creepymansion").orElse(null);
        Place beach = placeRepository.findByAliasName("crystalcovebeach").orElse(null);

        int created = 0;

        if (maltShop != null && fred != null && maltShop.findReviewByPerson(fred).isEmpty()) {
            Review review = createReview(fred, 5f, PriceRange.MODERATE, BigDecimal.valueOf(25),
                    "Great place, amazing dessert.");
            maltShop.addReview(review);
            maltShop.updateReviewSummary();
            placeRepository.save(maltShop);
            created++;
            logger.info("Created review by @{} for place @{}", fred.getAliasName(), maltShop.getAliasName());
        }

        if (mansion != null && velma != null && mansion.findReviewByPerson(velma).isEmpty()) {
            Review review = createReview(velma, 4f, PriceRange.ELEVATED, BigDecimal.valueOf(60),
                    "Interesting visit, lots of history. I recommend a guide." );
            mansion.addReview(review);
            mansion.updateReviewSummary();
            placeRepository.save(mansion);
            created++;
            logger.info("Created review by @{} for place @{}", velma.getAliasName(), mansion.getAliasName());
        }

        if (beach != null && shaggy != null && beach.findReviewByPerson(shaggy).isEmpty()) {
            Review review = createReview(shaggy, 4.5f, PriceRange.CHEAP, BigDecimal.valueOf(0),
                    "Perfect place to relax. Bring snacks!" );
            beach.addReview(review);
            beach.updateReviewSummary();
            placeRepository.save(beach);
            created++;
            logger.info("Created review by @{} for place @{}", shaggy.getAliasName(), beach.getAliasName());
        }

        // Service reviews
        Service guitarLessons = serviceRepository.findBySlug("guitar-lessons-bd01").orElse(null);
        Service investigation  = serviceRepository.findBySlug("investigation-consulting-fred01").orElse(null);
        Service renovation     = serviceRepository.findBySlug("home-renovation-jd01").orElse(null);

        if (guitarLessons != null && fred != null && guitarLessons.findReviewByPerson(fred).isEmpty()) {
            Review review = createReview(fred, 5f, PriceRange.MODERATE, BigDecimal.valueOf(120),
                    "Best guitar teacher around. Very patient and structured lessons.");
            guitarLessons.addReview(review);
            guitarLessons.updateReviewSummary();
            Service saved = serviceRepository.save(guitarLessons);
            eventPublisher.publishEvent(new ServiceSavedEvent(saved));
            created++;
            logger.info("Created review by @{} for service @{}", fred.getAliasName(), guitarLessons.getSlug());
        }

        if (investigation != null && velma != null && investigation.findReviewByPerson(velma).isEmpty()) {
            Review review = createReview(velma, 4.5f, PriceRange.ELEVATED, BigDecimal.valueOf(150),
                    "Very thorough and methodical. Solved our case in two sessions.");
            investigation.addReview(review);
            investigation.updateReviewSummary();
            Service saved = serviceRepository.save(investigation);
            eventPublisher.publishEvent(new ServiceSavedEvent(saved));
            created++;
            logger.info("Created review by @{} for service @{}", velma.getAliasName(), investigation.getSlug());
        }

        if (renovation != null && shaggy != null && renovation.findReviewByPerson(shaggy).isEmpty()) {
            Review review = createReview(shaggy, 4f, PriceRange.MODERATE, BigDecimal.valueOf(250),
                    "Great work, finished on time. Would definitely hire again.");
            renovation.addReview(review);
            renovation.updateReviewSummary();
            Service saved = serviceRepository.save(renovation);
            eventPublisher.publishEvent(new ServiceSavedEvent(saved));
            created++;
            logger.info("Created review by @{} for service @{}", shaggy.getAliasName(), renovation.getSlug());
        }

        if (created > 0) {
            logger.info("Created {} new test review(s)", created);
        } else {
            logger.info("All test reviews already exist or prerequisites missing");
        }
    }

    private Review createReview(Person person, Float rating, PriceRange priceRange, BigDecimal averageSpent, String commentary) {
        var price = new PriceEmbeddable(averageSpent, Locale.US);
        return Review.builder()
            .rating(rating)
            .priceRange(priceRange)
            .averageSpent(price)
            .commentary(commentary)
            .createdAt(LocalDate.now())
            .person(person)
            .build();
    }
}
