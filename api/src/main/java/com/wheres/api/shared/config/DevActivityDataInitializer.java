package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.entity.ActivitySchedule;
import com.wheres.api.activity.domain.model.*;
import com.wheres.api.activity.domain.repository.ActivityRepository;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.category.domain.repository.CategoryRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Component
@Profile("dev")
@Order(10)
public class DevActivityDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevActivityDataInitializer.class);

    // Reuse category IDs from DevPlaceDataInitializer
    private static final UUID PARK_CATEGORY_ID = UUID.fromString("6f7a8b9c-0d1e-2f3a-4b5c-6d7e8f9a0b1c");
    private static final UUID RESTAURANT_CATEGORY_ID = UUID.fromString("2b3c4d5e-6f7a-8b9c-0d1e-2f3a4b5c6d7e");
    private static final UUID BEACH_CATEGORY_ID = UUID.fromString("5e6f7a8b-9c0d-1e2f-3a4b-5c6d7e8f9a0b");
    private static final UUID PUBLIC_SQUARE_CATEGORY_ID = UUID.fromString("9c0d1e2f-3a4b-5c6d-7e8f-9a0b1c2d3e4f");
    private static final UUID MUSEUM_CATEGORY_ID = UUID.fromString("4d5e6f7a-8b9c-0d1e-2f3a-4b5c6d7e8f9a");

    private final ActivityRepository activityRepository;
    private final AccountRepository accountRepository;
    private final PersonRepository personRepository;
    private final PlaceRepository placeRepository;
    private final CategoryRepository categoryRepository;

    public DevActivityDataInitializer(ActivityRepository activityRepository,
                                       AccountRepository accountRepository,
                                       PersonRepository personRepository,
                                       PlaceRepository placeRepository,
                                       CategoryRepository categoryRepository) {
        this.activityRepository = activityRepository;
        this.accountRepository = accountRepository;
        this.personRepository = personRepository;
        this.placeRepository = placeRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Checking test activities...");

        // Load accounts
        Account fredAccount = accountRepository.findByUsername("fred@mysterymachine.com").orElse(null);
        Account shaggyAccount = accountRepository.findByUsername("shaggy@mysterymachine.com").orElse(null);
        Account velmaAccount = accountRepository.findByUsername("velma@mysterymachine.com").orElse(null);
        Account dylanAccount = accountRepository.findByUsername("bobdylan@greenwich.com").orElse(null);
        Account steveAccount = accountRepository.findByUsername("steve@avengers.org").orElse(null);
        Account peterAccount = accountRepository.findByUsername("peter@dailybugle.com").orElse(null);
        Account baezAccount = accountRepository.findByUsername("joanbaez@greenwich.com").orElse(null);
        Account uriAccount = accountRepository.findByUsername("uri@levine.vc").orElse(null);

        // Load places
        Place beach = placeRepository.findByAliasName("crystalcovebeach").orElse(null);
        Place maltShop = placeRepository.findByAliasName("themaltshop").orElse(null);
        Place townSquare = placeRepository.findByAliasName("crystalcovesquare").orElse(null);
        Place cafeWha = placeRepository.findByAliasName("cafewha").orElse(null);
        Place bitterEnd = placeRepository.findByAliasName("bitterend").orElse(null);
        Place washingtonPark = placeRepository.findByAliasName("washingtonsquarepark").orElse(null);
        Place museum = placeRepository.findByAliasName("crystalcovemuseum").orElse(null);
        Place starkTower = placeRepository.findByAliasName("starktower").orElse(null);
        Place techStartHub = placeRepository.findByAliasName("techstarthubnyc").orElse(null);

        // Load categories
        Category parkCat = categoryRepository.findById(PARK_CATEGORY_ID).orElse(null);
        Category restaurantCat = categoryRepository.findById(RESTAURANT_CATEGORY_ID).orElse(null);
        Category beachCat = categoryRepository.findById(BEACH_CATEGORY_ID).orElse(null);
        Category publicSquareCat = categoryRepository.findById(PUBLIC_SQUARE_CATEGORY_ID).orElse(null);
        Category museumCat = categoryRepository.findById(MUSEUM_CATEGORY_ID).orElse(null);

        int created = 0;

        // Wheres dayOfWeek: 1=Sun, 2=Mon, 3=Tue, 4=Wed, 5=Thu, 6=Fri, 7=Sat

        // 1. Futebol society — Tue/Thu 19h at Crystal Cove Beach
        if (fredAccount != null && beach != null) {
            created += createActivity(fredAccount.getId(),
                    "futebol-society-crystal-cove",
                    "Futebol Society",
                    "Weekly pick-up soccer on the beach. All skill levels welcome. Bring your own water!",
                    beach, beachCat,
                    List.of(
                            schedule(3, LocalTime.of(19, 0), LocalTime.of(21, 0), RecurrenceType.WEEKLY),  // Tue
                            schedule(5, LocalTime.of(19, 0), LocalTime.of(21, 0), RecurrenceType.WEEKLY)   // Thu
                    ),
                    true, null, null,
                    SkillLevel.ALL, 22,
                    List.of("soccer", "beach", "sports", "pick-up"),
                    ActivitySource.MANUAL);
        }

        // 2. Yoga no parque — Sat 7h at Washington Square Park
        if (baezAccount != null && washingtonPark != null) {
            created += createActivity(baezAccount.getId(),
                    "yoga-washington-square",
                    "Yoga in the Park",
                    "Morning yoga session by the fountain. Bring your mat. Beginners welcome! "
                            + "We start with gentle stretches and build up. Weather permitting.",
                    washingtonPark, parkCat,
                    List.of(schedule(7, LocalTime.of(7, 0), LocalTime.of(8, 30), RecurrenceType.WEEKLY)),  // Sat
                    true, null, null,
                    SkillLevel.ALL, 30,
                    List.of("yoga", "outdoors", "wellness", "morning"),
                    ActivitySource.MANUAL);
        }

        // 3. Roda de samba — Fri 21h at Cafe Wha
        if (dylanAccount != null && cafeWha != null) {
            created += createActivity(dylanAccount.getId(),
                    "roda-de-samba-cafewha",
                    "Roda de Samba",
                    "Bring your instrument or just your voice. Traditional samba circle every Friday night. "
                            + "We play pagode, samba de roda, and bossa nova. All are welcome.",
                    cafeWha, restaurantCat,
                    List.of(schedule(6, LocalTime.of(21, 0), LocalTime.of(23, 30), RecurrenceType.WEEKLY)),  // Fri
                    false, new BigDecimal("15.00"), "USD",
                    SkillLevel.ALL, 40,
                    List.of("samba", "music", "live", "friday-night"),
                    ActivitySource.MANUAL);
        }

        // 4. Clube do livro — Wed 19h30 at Crystal Cove Museum
        if (velmaAccount != null && museum != null) {
            created += createActivity(velmaAccount.getId(),
                    "clube-do-livro-museum",
                    "Crystal Cove Book Club",
                    "Monthly book club meeting at the museum's reading room. "
                            + "This month: 'The Name of the Rose' by Umberto Eco. "
                            + "Tea and cookies provided. Jinkies!",
                    museum, museumCat,
                    List.of(schedule(4, LocalTime.of(19, 30), LocalTime.of(21, 0), RecurrenceType.WEEKLY)),  // Wed
                    true, null, null,
                    SkillLevel.ALL, 15,
                    List.of("books", "reading", "culture", "discussion"),
                    ActivitySource.MANUAL);
        }

        // 5. Open Mic Night — Thu 20h at Bitter End
        if (dylanAccount != null && bitterEnd != null) {
            created += createActivity(dylanAccount.getId(),
                    "open-mic-bitter-end",
                    "Open Mic Night",
                    "Sign up at the door. Five minutes of fame on the same stage where legends played. "
                            + "All genres welcome — folk, rock, comedy, spoken word.",
                    bitterEnd, restaurantCat,
                    List.of(schedule(5, LocalTime.of(20, 0), LocalTime.of(23, 0), RecurrenceType.WEEKLY)),  // Thu
                    false, new BigDecimal("10.00"), "USD",
                    SkillLevel.ALL, 50,
                    List.of("open-mic", "music", "comedy", "live"),
                    ActivitySource.MANUAL);
        }

        // 6. Corrida comunitaria — Sun 6h at Crystal Cove Beach
        if (steveAccount != null && beach != null) {
            created += createActivity(steveAccount.getId(),
                    "corrida-comunitaria-beach",
                    "Community Morning Run",
                    "5K beach run every Sunday at sunrise. All paces welcome — we run together! "
                            + "Steve Rogers leads the warm-up. On your left!",
                    beach, beachCat,
                    List.of(schedule(1, LocalTime.of(6, 0), LocalTime.of(7, 30), RecurrenceType.WEEKLY)),  // Sun
                    true, null, null,
                    SkillLevel.ALL, null,
                    List.of("running", "fitness", "beach", "morning", "5k"),
                    ActivitySource.MANUAL);
        }

        // 7. Board Game Night — Mon 19h at Malt Shop
        if (shaggyAccount != null && maltShop != null) {
            created += createActivity(shaggyAccount.getId(),
                    "board-game-night-maltshop",
                    "Board Game Night",
                    "Like, bring your favorite board game and we'll play all night! "
                            + "Scooby Snacks provided. We have Clue, Monopoly, Catan, and more.",
                    maltShop, restaurantCat,
                    List.of(schedule(2, LocalTime.of(19, 0), LocalTime.of(22, 0), RecurrenceType.WEEKLY)),  // Mon
                    true, null, null,
                    SkillLevel.ALL, 20,
                    List.of("board-games", "social", "fun", "tabletop"),
                    ActivitySource.MANUAL);
        }

        // 8. Aula de culinaria — Sat 15h (biweekly) at Malt Shop
        if (shaggyAccount != null && maltShop != null) {
            created += createActivity(shaggyAccount.getId(),
                    "aula-culinaria-maltshop",
                    "Cooking Class",
                    "Biweekly cooking class at The Malt Shop. Learn to make the perfect milkshake, "
                            + "triple-decker sandwiches, and Scooby Snack recipes. Zoinks!",
                    maltShop, restaurantCat,
                    List.of(schedule(7, LocalTime.of(15, 0), LocalTime.of(17, 0), RecurrenceType.BIWEEKLY)),  // Sat
                    false, new BigDecimal("25.00"), "USD",
                    SkillLevel.BEGINNER, 12,
                    List.of("cooking", "food", "class", "beginner"),
                    ActivitySource.MANUAL);
        }

        // 9. Startup Pitch Night — Wed 18h at TechStart Hub
        if (uriAccount != null && techStartHub != null) {
            created += createActivity(uriAccount.getId(),
                    "pitch-night-techstart",
                    "Startup Pitch Night",
                    "Monthly pitch night for founders. 5-minute pitches, feedback from investors. "
                            + "Fall in love with the problem, not the solution.",
                    techStartHub, publicSquareCat,
                    List.of(schedule(4, LocalTime.of(18, 0), LocalTime.of(21, 0), RecurrenceType.MONTHLY_FIRST)),  // Wed
                    true, null, null,
                    SkillLevel.INTERMEDIATE, 60,
                    List.of("startup", "pitch", "networking", "entrepreneurs"),
                    ActivitySource.MANUAL);
        }

        // 10. Photography Walk — Sat 10h at Crystal Cove Town Square
        if (peterAccount != null && townSquare != null) {
            created += createActivity(peterAccount.getId(),
                    "photo-walk-crystalcove",
                    "Photography Walk",
                    "Explore Crystal Cove through the lens! Meet at the town square and walk through "
                            + "the best photo spots. All cameras welcome — phone cameras too. "
                            + "Tips from a Daily Bugle photographer included.",
                    townSquare, publicSquareCat,
                    List.of(schedule(7, LocalTime.of(10, 0), LocalTime.of(12, 0), RecurrenceType.WEEKLY)),  // Sat
                    true, null, null,
                    SkillLevel.ALL, null,
                    List.of("photography", "walking", "creative", "outdoor"),
                    ActivitySource.MANUAL);
        }

        if (created > 0) {
            logger.info("Created {} new test activity(ies)", created);
        } else {
            logger.info("All test activities already exist");
        }
    }

    private int createActivity(UUID ownerAccountId,
                                String slug,
                                String title,
                                String description,
                                Place place,
                                Category category,
                                List<ActivitySchedule> schedules,
                                boolean free,
                                BigDecimal price,
                                String currency,
                                SkillLevel skillLevel,
                                Integer capacity,
                                List<String> tags,
                                ActivitySource source) {
        if (activityRepository.findBySlug(slug).isPresent()) return 0;

        Person person = personRepository.findByAccountId(ownerAccountId).orElse(null);
        if (person == null) return 0;
        Alias ownerAlias = person.getAlias();

        Activity activity = new Activity(
                null,
                slug,
                ownerAccountId,
                ownerAlias,
                title,
                description,
                place,
                null,  // address — dev activities use a Place
                category,
                schedules,
                free,
                price,
                currency,
                skillLevel,
                capacity,
                ActivityStatus.ACTIVE,
                source,
                null,  // linkedCommunityAliasName
                null,  // photoUrls
                tags,
                0,     // participantCount
                null,  // nextOccurrence — will be calculated
                Instant.now(),
                Instant.now()
        );

        ZoneId tz = resolvePlaceTimezone(place);
        Instant next = activity.calculateNextOccurrence(tz);
        activity.setNextOccurrence(next);

                Activity saved = activityRepository.save(activity);
                java.util.List<String> photoUrls = DevSeedFileHelper.moveAliasFilesToId("activities", slug, saved.getId(), "photos");
                if (!photoUrls.isEmpty()) {
                        saved.setPhotoUrls(photoUrls);
                        activityRepository.save(saved);
                }
                logger.info("Created test activity: '{}' at {} ({} photo(s))", title, place.getName(), photoUrls.size());
        return 1;
    }

    private ActivitySchedule schedule(int dayOfWeek, LocalTime start, LocalTime end, RecurrenceType recurrence) {
        return ActivitySchedule.builder()
                .dayOfWeek(dayOfWeek)
                .startTime(start)
                .endTime(end)
                .recurrenceType(recurrence)
                .build();
    }

        private ZoneId resolvePlaceTimezone(Place place) {
                try {
                        var addr = place != null ? place.getEffectiveAddress() : null;
                        if (addr != null && addr.getStreet() != null
                                        && addr.getStreet().getCity() != null
                                        && addr.getStreet().getCity().getTimeZone() != null) {
                                return ZoneId.of(addr.getStreet().getCity().getTimeZone().getTimeZone());
                        }
                } catch (Exception ignored) {}
                return ZoneId.systemDefault();
        }
}
