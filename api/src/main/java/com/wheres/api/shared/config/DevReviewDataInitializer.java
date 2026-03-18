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
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.serviceProviderDocument.application.usecase.IndexServiceProviderUseCase;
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
@Order(7)
public class DevReviewDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevReviewDataInitializer.class);

    private final PersonRepository personRepository;
    private final PlaceRepository placeRepository;
    private final ServiceRepository serviceRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final IndexServiceProviderUseCase indexServiceProviderUseCase;
    private final ApplicationEventPublisher eventPublisher;

    public DevReviewDataInitializer(PersonRepository personRepository,
                                    PlaceRepository placeRepository,
                                    ServiceRepository serviceRepository,
                                    ServiceProviderRepository serviceProviderRepository,
                                    IndexServiceProviderUseCase indexServiceProviderUseCase,
                                    ApplicationEventPublisher eventPublisher) {
        this.personRepository = personRepository;
        this.placeRepository = placeRepository;
        this.serviceRepository = serviceRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.indexServiceProviderUseCase = indexServiceProviderUseCase;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Checking test reviews...");

        // ── Reviewers ──────────────────────────────────────────────────────────
        var fred          = personRepository.findByAliasName("fred").orElse(null);
        var velma         = personRepository.findByAliasName("velma").orElse(null);
        var shaggy        = personRepository.findByAliasName("shaggy").orElse(null);
        var daphne        = personRepository.findByAliasName("daphne").orElse(null);
        var bobdylan      = personRepository.findByAliasName("bobdylan").orElse(null);
        var urilevine     = personRepository.findByAliasName("urilevine").orElse(null);
        var joanbaez      = personRepository.findByAliasName("joanbaez").orElse(null);
        var allenginsberg = personRepository.findByAliasName("allenginsberg").orElse(null);
        var davevanronk   = personRepository.findByAliasName("davevanronk").orElse(null);

        int created = 0;

        // ── PLACE REVIEWS ──────────────────────────────────────────────────────

        // The Malt Shop
        Place maltShop = placeRepository.findByAliasName("themaltshop").orElse(null);
        if (maltShop != null) {
            if (fred    != null && maltShop.findReviewByPerson(fred).isEmpty())
                { maltShop.addReview(r(fred,    5f,  true,  PriceRange.MODERATE,   bd(25), "Best milkshakes in town! The chocolate malt is unmatched.", "themaltshop", ReviewedEntityType.PLACE)); created++; }
            if (velma   != null && maltShop.findReviewByPerson(velma).isEmpty())
                { maltShop.addReview(r(velma,   4f,  true,  PriceRange.CHEAP,      bd(12), "Quick lunch spot. Limited menu but everything is fresh.", "themaltshop", ReviewedEntityType.PLACE)); created++; }
            if (shaggy  != null && maltShop.findReviewByPerson(shaggy).isEmpty())
                { maltShop.addReview(r(shaggy,  5f,  true,  PriceRange.ECONOMICAL, bd(30), "Like, the greatest place on Earth. I come here every single day!", "themaltshop", ReviewedEntityType.PLACE)); created++; }
            if (bobdylan != null && maltShop.findReviewByPerson(bobdylan).isEmpty())
                { maltShop.addReview(r(bobdylan, 3f, null,  PriceRange.MODERATE,   bd(18), "Decent diner. Nothing special but gets the job done.", "themaltshop", ReviewedEntityType.PLACE)); created++; }
            if (joanbaez != null && maltShop.findReviewByPerson(joanbaez).isEmpty())
                { maltShop.addReview(r(joanbaez, 4f, true,  PriceRange.CHEAP,      bd(14), "Friendly staff, good vibes. The apple pie is wonderful.", "themaltshop", ReviewedEntityType.PLACE)); created++; }
            maltShop.updateReviewSummary();
            placeRepository.save(maltShop);
        }

        // Creepy Old Mansion
        Place mansion = placeRepository.findByAliasName("creepymansion").orElse(null);
        if (mansion != null) {
            if (velma    != null && mansion.findReviewByPerson(velma).isEmpty())
                { mansion.addReview(r(velma,    4f,  true,  PriceRange.ELEVATED,  bd(60), "Interesting visit, lots of history. I recommend hiring a guide.", "creepymansion", ReviewedEntityType.PLACE)); created++; }
            if (fred     != null && mansion.findReviewByPerson(fred).isEmpty())
                { mansion.addReview(r(fred,     3f,  null,  PriceRange.MODERATE,  bd(50), "Creepy atmosphere is great for the tour. Parking is terrible.", "creepymansion", ReviewedEntityType.PLACE)); created++; }
            if (shaggy   != null && mansion.findReviewByPerson(shaggy).isEmpty())
                { mansion.addReview(r(shaggy,   2f,  false, PriceRange.EXPENSIVE, bd(80), "Way overpriced. Plus it's genuinely haunted. ZOINKS!", "creepymansion", ReviewedEntityType.PLACE)); created++; }
            if (urilevine != null && mansion.findReviewByPerson(urilevine).isEmpty())
                { mansion.addReview(r(urilevine, 4f, true,  PriceRange.ELEVATED,  bd(65), "Unique experience. Worth the price for the architecture alone.", "creepymansion", ReviewedEntityType.PLACE)); created++; }
            mansion.updateReviewSummary();
            placeRepository.save(mansion);
        }

        // Crystal Cove Beach
        Place beach = placeRepository.findByAliasName("crystalcovebeach").orElse(null);
        if (beach != null) {
            if (shaggy   != null && beach.findReviewByPerson(shaggy).isEmpty())
                { beach.addReview(r(shaggy,   4.5f, true,  PriceRange.CHEAP, bd(0), "Perfect place to relax. Bring snacks!", "crystalcovebeach", ReviewedEntityType.PLACE)); created++; }
            if (fred     != null && beach.findReviewByPerson(fred).isEmpty())
                { beach.addReview(r(fred,     5f,   true,  PriceRange.CHEAP, bd(0), "Best beach in Crystal Cove. Clean water, breathtaking sunsets.", "crystalcovebeach", ReviewedEntityType.PLACE)); created++; }
            if (joanbaez != null && beach.findReviewByPerson(joanbaez).isEmpty())
                { beach.addReview(r(joanbaez, 5f,   true,  PriceRange.CHEAP, bd(5), "Peaceful and beautiful. Perfect for writing songs by the shore.", "crystalcovebeach", ReviewedEntityType.PLACE)); created++; }
            if (daphne   != null && beach.findReviewByPerson(daphne).isEmpty())
                { beach.addReview(r(daphne,   4f,   true,  PriceRange.CHEAP, bd(0), "Gorgeous beach! The rocks at low tide are absolutely stunning.", "crystalcovebeach", ReviewedEntityType.PLACE)); created++; }
            beach.updateReviewSummary();
            placeRepository.save(beach);
        }

        // Crystal Cove Museum
        Place museum = placeRepository.findByAliasName("crystalcovemuseum").orElse(null);
        if (museum != null) {
            if (velma    != null && museum.findReviewByPerson(velma).isEmpty())
                { museum.addReview(r(velma,    5f,  true, PriceRange.MODERATE,   bd(20), "Jinkies! The artifact collection is extraordinary. Spent three hours here.", "crystalcovemuseum", ReviewedEntityType.PLACE)); created++; }
            if (fred     != null && museum.findReviewByPerson(fred).isEmpty())
                { museum.addReview(r(fred,     4f,  true, PriceRange.MODERATE,   bd(18), "Great exhibits. The mystery gallery is particularly well curated.", "crystalcovemuseum", ReviewedEntityType.PLACE)); created++; }
            if (urilevine != null && museum.findReviewByPerson(urilevine).isEmpty())
                { museum.addReview(r(urilevine, 4f, true, PriceRange.ECONOMICAL, bd(15), "Surprisingly good for a small-town museum. Engaging displays.", "crystalcovemuseum", ReviewedEntityType.PLACE)); created++; }
            if (shaggy   != null && museum.findReviewByPerson(shaggy).isEmpty())
                { museum.addReview(r(shaggy,   3f,  null, PriceRange.MODERATE,   bd(20), "Cool exhibits but Scooby kept knocking things over. Not ideal.", "crystalcovemuseum", ReviewedEntityType.PLACE)); created++; }
            museum.updateReviewSummary();
            placeRepository.save(museum);
        }

        // Cafe Wha?
        Place cafeWha = placeRepository.findByAliasName("cafewha").orElse(null);
        if (cafeWha != null) {
            if (bobdylan     != null && cafeWha.findReviewByPerson(bobdylan).isEmpty())
                { cafeWha.addReview(r(bobdylan,     5f,   true, PriceRange.MODERATE,   bd(15), "This is where it all started. The stage that changed my life.", "cafewha", ReviewedEntityType.PLACE)); created++; }
            if (joanbaez     != null && cafeWha.findReviewByPerson(joanbaez).isEmpty())
                { cafeWha.addReview(r(joanbaez,     4.5f, true, PriceRange.CHEAP,      bd(10), "So many memories here. The open mic nights were legendary.", "cafewha", ReviewedEntityType.PLACE)); created++; }
            if (velma        != null && cafeWha.findReviewByPerson(velma).isEmpty())
                { cafeWha.addReview(r(velma,        4f,   true, PriceRange.ECONOMICAL, bd(12), "Great folk music venue. Intimate atmosphere, knowledgeable crowd.", "cafewha", ReviewedEntityType.PLACE)); created++; }
            if (davevanronk  != null && cafeWha.findReviewByPerson(davevanronk).isEmpty())
                { cafeWha.addReview(r(davevanronk,  5f,   true, PriceRange.CHEAP,      bd(8),  "My second home for years. The staff knows everyone by name.", "cafewha", ReviewedEntityType.PLACE)); created++; }
            if (urilevine    != null && cafeWha.findReviewByPerson(urilevine).isEmpty())
                { cafeWha.addReview(r(urilevine,    3f,   null, PriceRange.MODERATE,   bd(20), "Good music but very crowded. Not ideal for a business conversation.", "cafewha", ReviewedEntityType.PLACE)); created++; }
            cafeWha.updateReviewSummary();
            placeRepository.save(cafeWha);
        }

        // The Bitter End
        Place bitterEnd = placeRepository.findByAliasName("bitterend").orElse(null);
        if (bitterEnd != null) {
            if (bobdylan      != null && bitterEnd.findReviewByPerson(bobdylan).isEmpty())
                { bitterEnd.addReview(r(bobdylan,      4.5f, true, PriceRange.MODERATE,   bd(20), "Great sound, intimate crowd. Always feels like home.", "bitterend", ReviewedEntityType.PLACE)); created++; }
            if (joanbaez      != null && bitterEnd.findReviewByPerson(joanbaez).isEmpty())
                { bitterEnd.addReview(r(joanbaez,      5f,   true, PriceRange.MODERATE,   bd(25), "The acoustics are fantastic. History oozes from every wall.", "bitterend", ReviewedEntityType.PLACE)); created++; }
            if (allenginsberg != null && bitterEnd.findReviewByPerson(allenginsberg).isEmpty())
                { bitterEnd.addReview(r(allenginsberg, 4f,   true, PriceRange.ECONOMICAL, bd(15), "Poetry nights here are unforgettable. Raw, honest and real.", "bitterend", ReviewedEntityType.PLACE)); created++; }
            if (fred          != null && bitterEnd.findReviewByPerson(fred).isEmpty())
                { bitterEnd.addReview(r(fred,          4f,   true, PriceRange.MODERATE,   bd(22), "Discovered three amazing new bands in one night. Worth every penny.", "bitterend", ReviewedEntityType.PLACE)); created++; }
            bitterEnd.updateReviewSummary();
            placeRepository.save(bitterEnd);
        }

        // Village Vanguard
        Place villageVanguard = placeRepository.findByAliasName("villagevanguard").orElse(null);
        if (villageVanguard != null) {
            if (joanbaez    != null && villageVanguard.findReviewByPerson(joanbaez).isEmpty())
                { villageVanguard.addReview(r(joanbaez,    5f,  true, PriceRange.ELEVATED, bd(40), "The acoustics are perfect. A truly sacred space for music.", "villagevanguard", ReviewedEntityType.PLACE)); created++; }
            if (bobdylan    != null && villageVanguard.findReviewByPerson(bobdylan).isEmpty())
                { villageVanguard.addReview(r(bobdylan,    5f,  true, PriceRange.ELEVATED, bd(45), "Heard Miles Davis here once. Nothing has topped it since.", "villagevanguard", ReviewedEntityType.PLACE)); created++; }
            if (davevanronk != null && villageVanguard.findReviewByPerson(davevanronk).isEmpty())
                { villageVanguard.addReview(r(davevanronk, 5f,  true, PriceRange.ELEVATED, bd(35), "If you love jazz, this is your church. Reverential atmosphere.", "villagevanguard", ReviewedEntityType.PLACE)); created++; }
            if (urilevine   != null && villageVanguard.findReviewByPerson(urilevine).isEmpty())
                { villageVanguard.addReview(r(urilevine,   4f,  true, PriceRange.ELEVATED, bd(50), "Premium experience. The drinks are expensive but the music is worth it.", "villagevanguard", ReviewedEntityType.PLACE)); created++; }
            villageVanguard.updateReviewSummary();
            placeRepository.save(villageVanguard);
        }

        // White Horse Tavern
        Place whiteHorse = placeRepository.findByAliasName("whitehorsetavern").orElse(null);
        if (whiteHorse != null) {
            if (urilevine != null && whiteHorse.findReviewByPerson(urilevine).isEmpty())
                { whiteHorse.addReview(r(urilevine, 4f,  true, PriceRange.MODERATE,   bd(35), "Classic spot for a working lunch. Great vibe for brainstorming.", "whitehorsetavern", ReviewedEntityType.PLACE)); created++; }
            if (bobdylan  != null && whiteHorse.findReviewByPerson(bobdylan).isEmpty())
                { whiteHorse.addReview(r(bobdylan,  4f,  true, PriceRange.MODERATE,   bd(30), "History drips from every corner. Dylan Thomas would approve.", "whitehorsetavern", ReviewedEntityType.PLACE)); created++; }
            if (joanbaez  != null && whiteHorse.findReviewByPerson(joanbaez).isEmpty())
                { whiteHorse.addReview(r(joanbaez,  3f,  null, PriceRange.MODERATE,   bd(28), "A bit touristy now. Still charming but has lost some of its edge.", "whitehorsetavern", ReviewedEntityType.PLACE)); created++; }
            if (fred      != null && whiteHorse.findReviewByPerson(fred).isEmpty())
                { whiteHorse.addReview(r(fred,      4f,  true, PriceRange.ECONOMICAL, bd(22), "Great pub grub. The burgers are surprisingly good for a historic bar.", "whitehorsetavern", ReviewedEntityType.PLACE)); created++; }
            whiteHorse.updateReviewSummary();
            placeRepository.save(whiteHorse);
        }

        // ── SERVICE REVIEWS ────────────────────────────────────────────────────

        // Guitar Lessons (Bob Dylan's service — bob does NOT review his own)
        Service guitarLessons = serviceRepository.findBySlug("guitar-lessons-bd01").orElse(null);
        if (guitarLessons != null) {
            if (fred      != null && guitarLessons.findReviewByPerson(fred).isEmpty())
                { guitarLessons.addReview(r(fred,      5f,  true, PriceRange.MODERATE,  bd(120), "Best guitar teacher around. Very patient and structured lessons.", "guitar-lessons-bd01", ReviewedEntityType.SERVICE)); created++; }
            if (shaggy    != null && guitarLessons.findReviewByPerson(shaggy).isEmpty())
                { guitarLessons.addReview(r(shaggy,    4f,  true, PriceRange.MODERATE,  bd(110), "Like, totally groovy lessons! Bob knows every chord ever invented.", "guitar-lessons-bd01", ReviewedEntityType.SERVICE)); created++; }
            if (velma     != null && guitarLessons.findReviewByPerson(velma).isEmpty())
                { guitarLessons.addReview(r(velma,     5f,  true, PriceRange.ELEVATED,  bd(130), "Methodical and inspiring. My technique improved in just 3 sessions.", "guitar-lessons-bd01", ReviewedEntityType.SERVICE)); created++; }
            if (urilevine != null && guitarLessons.findReviewByPerson(urilevine).isEmpty())
                { guitarLessons.addReview(r(urilevine, 4f,  true, PriceRange.MODERATE,  bd(115), "Excellent fundamentals approach. Perfect for busy professionals.", "guitar-lessons-bd01", ReviewedEntityType.SERVICE)); created++; }
            guitarLessons.updateReviewSummary();
            Service saved = serviceRepository.save(guitarLessons);
            eventPublisher.publishEvent(new ServiceSavedEvent(saved));
        }

        // Investigation Consulting (Fred's service — fred does NOT review his own)
        Service investigation = serviceRepository.findBySlug("investigation-consulting-fred01").orElse(null);
        if (investigation != null) {
            if (velma     != null && investigation.findReviewByPerson(velma).isEmpty())
                { investigation.addReview(r(velma,     4.5f, true, PriceRange.ELEVATED, bd(150), "Very thorough and methodical. Solved our case in two sessions.", "investigation-consulting-fred01", ReviewedEntityType.SERVICE)); created++; }
            if (shaggy    != null && investigation.findReviewByPerson(shaggy).isEmpty())
                { investigation.addReview(r(shaggy,    4f,   true, PriceRange.ELEVATED, bd(140), "Fred's investigation skills are top-notch. Found the ghost in record time!", "investigation-consulting-fred01", ReviewedEntityType.SERVICE)); created++; }
            if (bobdylan  != null && investigation.findReviewByPerson(bobdylan).isEmpty())
                { investigation.addReview(r(bobdylan,  5f,   true, PriceRange.MODERATE, bd(130), "Hired for a background check on a business partner. Professional and discreet.", "investigation-consulting-fred01", ReviewedEntityType.SERVICE)); created++; }
            if (joanbaez  != null && investigation.findReviewByPerson(joanbaez).isEmpty())
                { investigation.addReview(r(joanbaez,  4f,   true, PriceRange.ELEVATED, bd(155), "Impeccable attention to detail. Highly professional service.", "investigation-consulting-fred01", ReviewedEntityType.SERVICE)); created++; }
            investigation.updateReviewSummary();
            Service saved = serviceRepository.save(investigation);
            eventPublisher.publishEvent(new ServiceSavedEvent(saved));
        }

        // Home Renovation (John Doe's service)
        Service renovation = serviceRepository.findBySlug("home-renovation-jd01").orElse(null);
        if (renovation != null) {
            if (shaggy   != null && renovation.findReviewByPerson(shaggy).isEmpty())
                { renovation.addReview(r(shaggy,   4f,  true, PriceRange.MODERATE,  bd(250), "Great work, finished on time. Would definitely hire again.", "home-renovation-jd01", ReviewedEntityType.SERVICE)); created++; }
            if (fred     != null && renovation.findReviewByPerson(fred).isEmpty())
                { renovation.addReview(r(fred,     5f,  true, PriceRange.MODERATE,  bd(220), "Transformed our garage into a proper workspace. Excellent craftsmanship.", "home-renovation-jd01", ReviewedEntityType.SERVICE)); created++; }
            if (velma    != null && renovation.findReviewByPerson(velma).isEmpty())
                { renovation.addReview(r(velma,    4f,  true, PriceRange.ELEVATED,  bd(280), "Good work but slightly over budget. The final result is beautiful.", "home-renovation-jd01", ReviewedEntityType.SERVICE)); created++; }
            if (bobdylan != null && renovation.findReviewByPerson(bobdylan).isEmpty())
                { renovation.addReview(r(bobdylan, 3f,  null, PriceRange.MODERATE,  bd(260), "Decent work. A few finishing details were rushed but overall acceptable.", "home-renovation-jd01", ReviewedEntityType.SERVICE)); created++; }
            renovation.updateReviewSummary();
            Service saved = serviceRepository.save(renovation);
            eventPublisher.publishEvent(new ServiceSavedEvent(saved));
        }

        // Startup Mentoring (Uri's service — uri does NOT review his own)
        Service startupMentoring = serviceRepository.findBySlug("startup-mentoring-uri01").orElse(null);
        if (startupMentoring != null) {
            if (bobdylan != null && startupMentoring.findReviewByPerson(bobdylan).isEmpty())
                { startupMentoring.addReview(r(bobdylan, 4f,  true, PriceRange.ELEVATED,  bd(500), "Eye-opening session. Uri really knows how to find the right problem.", "startup-mentoring-uri01", ReviewedEntityType.SERVICE)); created++; }
            if (joanbaez != null && startupMentoring.findReviewByPerson(joanbaez).isEmpty())
                { startupMentoring.addReview(r(joanbaez, 5f,  true, PriceRange.ELEVATED,  bd(480), "Uri's framework completely changed how I approach my projects.", "startup-mentoring-uri01", ReviewedEntityType.SERVICE)); created++; }
            if (fred     != null && startupMentoring.findReviewByPerson(fred).isEmpty())
                { startupMentoring.addReview(r(fred,     4f,  true, PriceRange.ELEVATED,  bd(520), "Excellent strategic guidance. Well worth the investment.", "startup-mentoring-uri01", ReviewedEntityType.SERVICE)); created++; }
            if (velma    != null && startupMentoring.findReviewByPerson(velma).isEmpty())
                { startupMentoring.addReview(r(velma,    5f,  true, PriceRange.EXPENSIVE, bd(550), "Uri's insight on product-market fit was exactly what we needed. Transformative.", "startup-mentoring-uri01", ReviewedEntityType.SERVICE)); created++; }
            startupMentoring.updateReviewSummary();
            Service saved = serviceRepository.save(startupMentoring);
            eventPublisher.publishEvent(new ServiceSavedEvent(saved));
        }

        // Songwriting Coaching (Bob Dylan's service — bob does NOT review his own)
        Service songwritingCoaching = serviceRepository.findBySlug("songwriting-coaching-bd02").orElse(null);
        if (songwritingCoaching != null) {
            if (urilevine != null && songwritingCoaching.findReviewByPerson(urilevine).isEmpty())
                { songwritingCoaching.addReview(r(urilevine, 5f,  true, PriceRange.ELEVATED, bd(400), "Bob helped me see storytelling from a completely new angle. Highly recommend.", "songwriting-coaching-bd02", ReviewedEntityType.SERVICE)); created++; }
            if (fred      != null && songwritingCoaching.findReviewByPerson(fred).isEmpty())
                { songwritingCoaching.addReview(r(fred,      4f,  true, PriceRange.MODERATE, bd(380), "Great coaching. Bob has a way of drawing out your authentic voice.", "songwriting-coaching-bd02", ReviewedEntityType.SERVICE)); created++; }
            if (joanbaez  != null && songwritingCoaching.findReviewByPerson(joanbaez).isEmpty())
                { songwritingCoaching.addReview(r(joanbaez,  5f,  true, PriceRange.ELEVATED, bd(420), "Transformative. Bob's insight into melody and meaning is unparalleled.", "songwriting-coaching-bd02", ReviewedEntityType.SERVICE)); created++; }
            if (velma     != null && songwritingCoaching.findReviewByPerson(velma).isEmpty())
                { songwritingCoaching.addReview(r(velma,     4f,  true, PriceRange.ELEVATED, bd(410), "Scientifically structured songwriting lessons. More methodical than I expected.", "songwriting-coaching-bd02", ReviewedEntityType.SERVICE)); created++; }
            songwritingCoaching.updateReviewSummary();
            Service saved = serviceRepository.save(songwritingCoaching);
            eventPublisher.publishEvent(new ServiceSavedEvent(saved));
        }

        // ── SERVICE PROVIDER REVIEWS ───────────────────────────────────────────

        // John Doe — Handyman (johndoe not in reviewer pool)
        ServiceProvider johndoePro = serviceProviderRepository.findByAliasName("johndoe-pro").orElse(null);
        if (johndoePro != null) {
            if (shaggy   != null && johndoePro.findReviewByPerson(shaggy).isEmpty())
                { johndoePro.addReview(r(shaggy,   4f,  true, null, null, "Fixed my pipes in one visit. Very professional and efficient.", "johndoe-pro", ReviewedEntityType.SERVICE_PROVIDER)); created++; }
            if (velma    != null && johndoePro.findReviewByPerson(velma).isEmpty())
                { johndoePro.addReview(r(velma,    5f,  true, null, null, "Outstanding service. John diagnosed the issue quickly and fixed everything.", "johndoe-pro", ReviewedEntityType.SERVICE_PROVIDER)); created++; }
            if (bobdylan != null && johndoePro.findReviewByPerson(bobdylan).isEmpty())
                { johndoePro.addReview(r(bobdylan, 4f,  true, null, null, "Solid work on my home studio renovation. Fair price for quality work.", "johndoe-pro", ReviewedEntityType.SERVICE_PROVIDER)); created++; }
            if (fred     != null && johndoePro.findReviewByPerson(fred).isEmpty())
                { johndoePro.addReview(r(fred,     5f,  true, null, null, "Repaired three broken doors and painted the garage in one day. Incredible.", "johndoe-pro", ReviewedEntityType.SERVICE_PROVIDER)); created++; }
            johndoePro.updateReviewSummary();
            ServiceProvider savedSp = serviceProviderRepository.save(johndoePro);
            indexServiceProviderUseCase.execute(savedSp);
        }

        // Shaggy Pet Care (shaggy does NOT review himself)
        ServiceProvider shaggyGroomer = serviceProviderRepository.findByAliasName("shaggy-groomer").orElse(null);
        if (shaggyGroomer != null) {
            if (velma    != null && shaggyGroomer.findReviewByPerson(velma).isEmpty())
                { shaggyGroomer.addReview(r(velma,    5f,  true,  null, null, "My dog looks amazing after every session. So gentle and caring!", "shaggy-groomer", ReviewedEntityType.SERVICE_PROVIDER)); created++; }
            if (fred     != null && shaggyGroomer.findReviewByPerson(fred).isEmpty())
                { shaggyGroomer.addReview(r(fred,     4f,  true,  null, null, "Great grooming job. My dog came back happy and smelling wonderful.", "shaggy-groomer", ReviewedEntityType.SERVICE_PROVIDER)); created++; }
            if (joanbaez != null && shaggyGroomer.findReviewByPerson(joanbaez).isEmpty())
                { shaggyGroomer.addReview(r(joanbaez, 5f,  true,  null, null, "Shaggy has a natural gift with animals. My anxious poodle was completely relaxed.", "shaggy-groomer", ReviewedEntityType.SERVICE_PROVIDER)); created++; }
            if (bobdylan != null && shaggyGroomer.findReviewByPerson(bobdylan).isEmpty())
                { shaggyGroomer.addReview(r(bobdylan, 3f,  false, null, null, "A bit rough with my border collie. The haircut was fine but the dog was stressed.", "shaggy-groomer", ReviewedEntityType.SERVICE_PROVIDER)); created++; }
            shaggyGroomer.updateReviewSummary();
            ServiceProvider savedSp = serviceProviderRepository.save(shaggyGroomer);
            indexServiceProviderUseCase.execute(savedSp);
        }

        // Velma Tech Consulting (velma does NOT review herself)
        ServiceProvider velmaTech = serviceProviderRepository.findByAliasName("velma-tech").orElse(null);
        if (velmaTech != null) {
            if (fred      != null && velmaTech.findReviewByPerson(fred).isEmpty())
                { velmaTech.addReview(r(fred,      5f,  true, null, null, "Solved a nasty virus in minutes. Also set up a network that runs perfectly.", "velma-tech", ReviewedEntityType.SERVICE_PROVIDER)); created++; }
            if (shaggy    != null && velmaTech.findReviewByPerson(shaggy).isEmpty())
                { velmaTech.addReview(r(shaggy,    4f,  true, null, null, "Like, she set up the whole home network for me. Super patient explaining everything.", "velma-tech", ReviewedEntityType.SERVICE_PROVIDER)); created++; }
            if (urilevine != null && velmaTech.findReviewByPerson(urilevine).isEmpty())
                { velmaTech.addReview(r(urilevine, 5f,  true, null, null, "Top-tier cybersecurity consulting. Identified vulnerabilities we had no idea about.", "velma-tech", ReviewedEntityType.SERVICE_PROVIDER)); created++; }
            if (joanbaez  != null && velmaTech.findReviewByPerson(joanbaez).isEmpty())
                { velmaTech.addReview(r(joanbaez,  4f,  true, null, null, "Helped me recover files I thought were lost forever. Efficient and professional.", "velma-tech", ReviewedEntityType.SERVICE_PROVIDER)); created++; }
            velmaTech.updateReviewSummary();
            ServiceProvider savedSp = serviceProviderRepository.save(velmaTech);
            indexServiceProviderUseCase.execute(savedSp);
        }

        if (created > 0) {
            logger.info("Created {} new test review(s)", created);
        } else {
            logger.info("All test reviews already exist or prerequisites missing");
        }
    }

    private Review r(Person person, Float rating, Boolean recommends,
                     PriceRange priceRange, BigDecimal averageSpent,
                     String commentary, String slug, ReviewedEntityType type) {
        PriceEmbeddable price = averageSpent != null ? new PriceEmbeddable(averageSpent, Locale.US) : null;
        return Review.builder()
                .rating(rating)
                .recommends(recommends)
                .priceRange(priceRange)
                .averageSpent(price)
                .commentary(commentary)
                .createdAt(Instant.now())
                .person(person)
                .reviewedEntitySlug(slug)
                .reviewedEntityType(type)
                .build();
    }

    private BigDecimal bd(double v) {
        return BigDecimal.valueOf(v);
    }
}
