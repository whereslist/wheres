package com.wheres.api.shared.config;

import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.review.domain.entity.Review;
import com.wheres.api.review.domain.model.ReviewedEntityType;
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
import java.time.Instant;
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
        var bobdylan = personRepository.findByAliasName("bobdylan").orElse(null);
        var urilevine = personRepository.findByAliasName("urilevine").orElse(null);
        var joanbaez = personRepository.findByAliasName("joanbaez").orElse(null);

        Place maltShop = placeRepository.findByAliasName("themaltshop").orElse(null);
        Place mansion = placeRepository.findByAliasName("creepymansion").orElse(null);
        Place beach = placeRepository.findByAliasName("crystalcovebeach").orElse(null);
        Place cafeWha = placeRepository.findByAliasName("cafewha").orElse(null);
        Place bitterEnd = placeRepository.findByAliasName("bitterend").orElse(null);
        Place villageVanguard = placeRepository.findByAliasName("villagevanguard").orElse(null);
        Place whiteHorse = placeRepository.findByAliasName("whitehorsetavern").orElse(null);

        int created = 0;

        // --- Scooby-Doo characters reviews ---

        if (maltShop != null && fred != null && maltShop.findReviewByPerson(fred).isEmpty()) {
            Review review = createReview(fred, 5f, PriceRange.MODERATE, BigDecimal.valueOf(25),
                    "Great place, amazing dessert.",
                    maltShop.getAliasName(), ReviewedEntityType.PLACE);
            maltShop.addReview(review);
            maltShop.updateReviewSummary();
            placeRepository.save(maltShop);
            created++;
            logger.info("Created review by @{} for place @{}", fred.getAliasName(), maltShop.getAliasName());
        }

        if (mansion != null && velma != null && mansion.findReviewByPerson(velma).isEmpty()) {
            Review review = createReview(velma, 4f, PriceRange.ELEVATED, BigDecimal.valueOf(60),
                    "Interesting visit, lots of history. I recommend a guide.",
                    mansion.getAliasName(), ReviewedEntityType.PLACE);
            mansion.addReview(review);
            mansion.updateReviewSummary();
            placeRepository.save(mansion);
            created++;
            logger.info("Created review by @{} for place @{}", velma.getAliasName(), mansion.getAliasName());
        }

        if (beach != null && shaggy != null && beach.findReviewByPerson(shaggy).isEmpty()) {
            Review review = createReview(shaggy, 4.5f, PriceRange.CHEAP, BigDecimal.valueOf(0),
                    "Perfect place to relax. Bring snacks!",
                    beach.getAliasName(), ReviewedEntityType.PLACE);
            beach.addReview(review);
            beach.updateReviewSummary();
            placeRepository.save(beach);
            created++;
            logger.info("Created review by @{} for place @{}", shaggy.getAliasName(), beach.getAliasName());
        }

        // --- Greenwich Village characters reviews (place) ---

        if (cafeWha != null && bobdylan != null && cafeWha.findReviewByPerson(bobdylan).isEmpty()) {
            Review review = createReview(bobdylan, 5f, PriceRange.MODERATE, BigDecimal.valueOf(15),
                    "This is where it all started. The stage that changed my life.",
                    cafeWha.getAliasName(), ReviewedEntityType.PLACE);
            cafeWha.addReview(review);
            cafeWha.updateReviewSummary();
            cafeWha = placeRepository.save(cafeWha);
            created++;
            logger.info("Created review by @{} for place @{}", bobdylan.getAliasName(), cafeWha.getAliasName());
        }

        if (bitterEnd != null && bobdylan != null && bitterEnd.findReviewByPerson(bobdylan).isEmpty()) {
            Review review = createReview(bobdylan, 4.5f, PriceRange.MODERATE, BigDecimal.valueOf(20),
                    "Great sound, intimate crowd. Always feels like home.",
                    bitterEnd.getAliasName(), ReviewedEntityType.PLACE);
            bitterEnd.addReview(review);
            bitterEnd.updateReviewSummary();
            placeRepository.save(bitterEnd);
            created++;
            logger.info("Created review by @{} for place @{}", bobdylan.getAliasName(), bitterEnd.getAliasName());
        }

        if (villageVanguard != null && joanbaez != null && villageVanguard.findReviewByPerson(joanbaez).isEmpty()) {
            Review review = createReview(joanbaez, 5f, PriceRange.ELEVATED, BigDecimal.valueOf(40),
                    "The acoustics are perfect. A truly sacred space for music.",
                    villageVanguard.getAliasName(), ReviewedEntityType.PLACE);
            villageVanguard.addReview(review);
            villageVanguard.updateReviewSummary();
            placeRepository.save(villageVanguard);
            created++;
            logger.info("Created review by @{} for place @{}", joanbaez.getAliasName(), villageVanguard.getAliasName());
        }

        if (whiteHorse != null && urilevine != null && whiteHorse.findReviewByPerson(urilevine).isEmpty()) {
            Review review = createReview(urilevine, 4f, PriceRange.MODERATE, BigDecimal.valueOf(35),
                    "Classic spot for a working lunch. Great vibe for brainstorming.",
                    whiteHorse.getAliasName(), ReviewedEntityType.PLACE);
            whiteHorse.addReview(review);
            whiteHorse.updateReviewSummary();
            placeRepository.save(whiteHorse);
            created++;
            logger.info("Created review by @{} for place @{}", urilevine.getAliasName(), whiteHorse.getAliasName());
        }

        if (cafeWha != null && joanbaez != null && cafeWha.findReviewByPerson(joanbaez).isEmpty()) {
            Review review = createReview(joanbaez, 4.5f, PriceRange.CHEAP, BigDecimal.valueOf(10),
                    "So many memories here. The open mic nights were legendary.",
                    cafeWha.getAliasName(), ReviewedEntityType.PLACE);
            cafeWha.addReview(review);
            cafeWha.updateReviewSummary();
            placeRepository.save(cafeWha);
            created++;
            logger.info("Created review by @{} for place @{}", joanbaez.getAliasName(), cafeWha.getAliasName());
        }

        // --- Service reviews ---

        Service guitarLessons = serviceRepository.findBySlug("guitar-lessons-bd01").orElse(null);
        Service investigation  = serviceRepository.findBySlug("investigation-consulting-fred01").orElse(null);
        Service renovation     = serviceRepository.findBySlug("home-renovation-jd01").orElse(null);
        Service startupMentoring = serviceRepository.findBySlug("startup-mentoring-uri01").orElse(null);
        Service songwritingCoaching = serviceRepository.findBySlug("songwriting-coaching-bd02").orElse(null);

        if (guitarLessons != null && fred != null && guitarLessons.findReviewByPerson(fred).isEmpty()) {
            Review review = createReview(fred, 5f, PriceRange.MODERATE, BigDecimal.valueOf(120),
                    "Best guitar teacher around. Very patient and structured lessons.",
                    guitarLessons.getSlug(), ReviewedEntityType.SERVICE);
            guitarLessons.addReview(review);
            guitarLessons.updateReviewSummary();
            Service saved = serviceRepository.save(guitarLessons);
            eventPublisher.publishEvent(new ServiceSavedEvent(saved));
            created++;
            logger.info("Created review by @{} for service @{}", fred.getAliasName(), guitarLessons.getSlug());
        }

        if (investigation != null && velma != null && investigation.findReviewByPerson(velma).isEmpty()) {
            Review review = createReview(velma, 4.5f, PriceRange.ELEVATED, BigDecimal.valueOf(150),
                    "Very thorough and methodical. Solved our case in two sessions.",
                    investigation.getSlug(), ReviewedEntityType.SERVICE);
            investigation.addReview(review);
            investigation.updateReviewSummary();
            Service saved = serviceRepository.save(investigation);
            eventPublisher.publishEvent(new ServiceSavedEvent(saved));
            created++;
            logger.info("Created review by @{} for service @{}", velma.getAliasName(), investigation.getSlug());
        }

        if (renovation != null && shaggy != null && renovation.findReviewByPerson(shaggy).isEmpty()) {
            Review review = createReview(shaggy, 4f, PriceRange.MODERATE, BigDecimal.valueOf(250),
                    "Great work, finished on time. Would definitely hire again.",
                    renovation.getSlug(), ReviewedEntityType.SERVICE);
            renovation.addReview(review);
            renovation.updateReviewSummary();
            Service saved = serviceRepository.save(renovation);
            eventPublisher.publishEvent(new ServiceSavedEvent(saved));
            created++;
            logger.info("Created review by @{} for service @{}", shaggy.getAliasName(), renovation.getSlug());
        }

        if (startupMentoring != null && bobdylan != null && startupMentoring.findReviewByPerson(bobdylan).isEmpty()) {
            Review review = createReview(bobdylan, 4f, PriceRange.ELEVATED, BigDecimal.valueOf(500),
                    "Eye-opening session. Uri really knows how to find the right problem.",
                    startupMentoring.getSlug(), ReviewedEntityType.SERVICE);
            startupMentoring.addReview(review);
            startupMentoring.updateReviewSummary();
            Service saved = serviceRepository.save(startupMentoring);
            eventPublisher.publishEvent(new ServiceSavedEvent(saved));
            created++;
            logger.info("Created review by @{} for service @{}", bobdylan.getAliasName(), startupMentoring.getSlug());
        }

        if (songwritingCoaching != null && urilevine != null && songwritingCoaching.findReviewByPerson(urilevine).isEmpty()) {
            Review review = createReview(urilevine, 5f, PriceRange.ELEVATED, BigDecimal.valueOf(400),
                    "Bob helped me see storytelling from a completely new angle. Highly recommend.",
                    songwritingCoaching.getSlug(), ReviewedEntityType.SERVICE);
            songwritingCoaching.addReview(review);
            songwritingCoaching.updateReviewSummary();
            Service saved = serviceRepository.save(songwritingCoaching);
            eventPublisher.publishEvent(new ServiceSavedEvent(saved));
            created++;
            logger.info("Created review by @{} for service @{}", urilevine.getAliasName(), songwritingCoaching.getSlug());
        }

        if (created > 0) {
            logger.info("Created {} new test review(s)", created);
        } else {
            logger.info("All test reviews already exist or prerequisites missing");
        }
    }

    private Review createReview(Person person, Float rating, PriceRange priceRange,
                                 BigDecimal averageSpent, String commentary,
                                 String reviewedEntitySlug, ReviewedEntityType reviewedEntityType) {
        var price = new PriceEmbeddable(averageSpent, Locale.US);
        return Review.builder()
            .rating(rating)
            .priceRange(priceRange)
            .averageSpent(price)
            .commentary(commentary)
            .createdAt(Instant.now())
            .person(person)
            .reviewedEntitySlug(reviewedEntitySlug)
            .reviewedEntityType(reviewedEntityType)
            .build();
    }
}
