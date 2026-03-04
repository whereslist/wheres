package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.favorite.infrastructure.persistence.FavoriteEntity;
import com.wheres.api.favorite.infrastructure.persistence.SpringDataFavoriteRepository;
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

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Seeds favorite relationships between dev persons, places and events.
 * <p>
 * Runs after follows ({@code @Order(8)}) so every entity already exists.
 * Favorites represent a smaller, more curated subset compared to follows —
 * a user favorites only the things they truly love.
 * <p>
 * Each favorite is idempotent — skipped when a row with the same
 * (followerId, targetType, targetId) already exists.
 *
 * @author DevSeed
 * @since 1.0
 */
@Component
@Profile("dev")
@Order(8)
public class DevFavoriteDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevFavoriteDataInitializer.class);

    private static final String PERSON = "PERSON";
    private static final String PLACE  = "PLACE";
    private static final String EVENT  = "EVENT";

    private final AccountRepository accountRepository;
    private final PersonRepository personRepository;
    private final PlaceRepository placeRepository;
    private final EventRepository eventRepository;
    private final SpringDataFavoriteRepository favoriteRepository;

    public DevFavoriteDataInitializer(AccountRepository accountRepository,
                                     PersonRepository personRepository,
                                     PlaceRepository placeRepository,
                                     EventRepository eventRepository,
                                     SpringDataFavoriteRepository favoriteRepository) {
        this.accountRepository = accountRepository;
        this.personRepository = personRepository;
        this.placeRepository = placeRepository;
        this.eventRepository = eventRepository;
        this.favoriteRepository = favoriteRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Checking test favorites...");

        // ── Load accounts (followerId = account.id) ────────────────────────────
        Account fredAcct     = account("fred@mysterymachine.com");
        Account daphneAcct   = account("daphne@mysterymachine.com");
        Account velmaAcct    = account("velma@mysterymachine.com");
        Account shaggyAcct   = account("shaggy@mysterymachine.com");
        Account scoobyAcct   = account("scooby@mysterymachine.com");
        Account dylanAcct    = account("bobdylan@greenwich.com");
        Account kerouacAcct  = account("jackkerouac@greenwich.com");
        Account ginsbergAcct = account("allenginsberg@greenwich.com");
        Account baezAcct     = account("joanbaez@greenwich.com");
        Account vanronkAcct  = account("davevanronk@greenwich.com");
        Account uriAcct      = account("uri@levine.vc");
        Account johndoeAcct  = account("johndoe@email.com");
        Account janesmithAcct = account("janesmith@email.com");
        Account peterAcct    = account("peter@dailybugle.com");
        Account mjAcct       = account("mj@midtown.edu");
        Account nedAcct      = account("ned@midtown.edu");
        Account tonyAcct     = account("tony@starkindustries.com");
        Account steveAcct    = account("steve@avengers.org");
        Account natashaAcct  = account("natasha@avengers.org");

        // ── Load persons ───────────────────────────────────────────────────────
        Person fred     = person("fred");
        Person daphne   = person("daphne");
        Person velma    = person("velma");
        Person shaggy   = person("shaggy");
        Person scooby   = person("scoobydoo");
        Person dylan    = person("bobdylan");
        Person kerouac  = person("jackkerouac");
        Person ginsberg = person("allenginsberg");
        Person baez     = person("joanbaez");
        Person vanronk  = person("davevanronk");
        Person uri      = person("urilevine");
        Person peter    = person("peterparker");
        Person mj       = person("mjwatson");
        Person ned      = person("nedleeds");
        Person tony     = person("tonystark");
        Person steve    = person("steverogers");
        Person natasha  = person("natasharomanoff");

        // ── Load places ────────────────────────────────────────────────────────
        Place mysteryInc       = place("mysteryinc");
        Place maltShop         = place("themaltshop");
        Place museum           = place("crystalcovemuseum");
        Place snackStand       = place("scoobyssnackstand");
        Place beach            = place("crystalcovebeach");
        Place cafeWha          = place("cafewha");
        Place bitterEnd        = place("bitterend");
        Place whiteHorse       = place("whitehorsetavern");
        Place washingtonPark   = place("washingtonsquarepark");
        Place villageVanguard  = place("villagevanguard");
        Place garageVC         = place("garagevcnyc");
        Place techStartHub     = place("techstarthubnyc");
        Place starkTower       = place("starktower");
        Place dailyBugle       = place("dailybugle");
        Place avengersCompound = place("avengerscompound");
        Place midtownSchool    = place("midtownschooloftech");
        Place shieldHQ         = place("shieldheadquarters");

        // ── Load events ────────────────────────────────────────────────────────
        Event mysteryNight     = event("mysterynightatmuseum");
        Event beachBonfire     = event("beachbonfirecluehunt");
        Event foodFest         = event("crystalcovefoodfest");
        Event la2028           = event("la2028");
        Event folkRevival      = event("folkrevival");
        Event folkNight        = event("folknightcafewha");
        Event baezLive         = event("joanbaezlivevanguard");
        Event washSqFolk       = event("washingtonsqfolkfest");
        Event howlPoetry       = event("howlbeatpoetry");
        Event beatLiterary     = event("beatliterarycircle");
        Event startupWeek      = event("uristartupweek");
        Event keynote          = event("fallinlovekeynote");
        Event starkExpo        = event("starkexpolive");
        Event spideyPresser    = event("spideyphotopresser");
        Event avengersTraining = event("avengerstrainingday");
        Event spideyQA         = event("friendlyneighborhoodqa");
        Event scienceFair      = event("midtownsciencefair");
        Event shieldBriefing   = event("shieldsecuritybriefing");

        int created = 0;
        Instant base = Instant.now().minus(20, ChronoUnit.DAYS);

        // =====================================================================
        // PERSON favorites — only the closest bonds
        // =====================================================================

        // Fred & Daphne are each other's favorites (romantic bond)
        created += fav(fredAcct, PERSON, daphne, base.plus(1, ChronoUnit.HOURS));
        created += fav(daphneAcct, PERSON, fred, base.plus(1, ChronoUnit.HOURS));

        // Shaggy & Scooby — inseparable pair
        created += fav(shaggyAcct, PERSON, scooby, base.plus(2, ChronoUnit.HOURS));
        created += fav(scoobyAcct, PERSON, shaggy, base.plus(2, ChronoUnit.HOURS));

        // Velma favorites the brain of the group
        created += fav(velmaAcct, PERSON, dylan, base.plus(3, ChronoUnit.HOURS));

        // Dylan & Baez — legendary musical partnership
        created += fav(dylanAcct, PERSON, baez, base.plus(4, ChronoUnit.HOURS));
        created += fav(baezAcct, PERSON, dylan, base.plus(4, ChronoUnit.HOURS));

        // Ginsberg & Kerouac — Beat Generation soulmates
        created += fav(ginsbergAcct, PERSON, kerouac, base.plus(5, ChronoUnit.HOURS));
        created += fav(kerouacAcct, PERSON, ginsberg, base.plus(5, ChronoUnit.HOURS));

        // Van Ronk admires Dylan (mentored him)
        created += fav(vanronkAcct, PERSON, dylan, base.plus(6, ChronoUnit.HOURS));

        // Uri favorites innovative thinkers
        created += fav(uriAcct, PERSON, velma, base.plus(7, ChronoUnit.HOURS));

        // John & Jane favorite icons
        created += fav(johndoeAcct, PERSON, dylan, base.plus(8, ChronoUnit.HOURS));
        created += fav(johndoeAcct, PERSON, uri, base.plus(9, ChronoUnit.HOURS));
        created += fav(janesmithAcct, PERSON, baez, base.plus(8, ChronoUnit.HOURS));
        created += fav(janesmithAcct, PERSON, scooby, base.plus(9, ChronoUnit.HOURS));

        // =====================================================================
        // PLACE favorites — only the most special spots
        // =====================================================================

        // Fred's favorite: Mystery Inc. HQ — his life's work
        created += fav(fredAcct, PLACE, mysteryInc, base.plus(10, ChronoUnit.HOURS));
        created += fav(fredAcct, PLACE, beach, base.plus(11, ChronoUnit.HOURS));

        // Daphne loves the Malt Shop
        created += fav(daphneAcct, PLACE, maltShop, base.plus(10, ChronoUnit.HOURS));

        // Velma's favorite: the Museum — knowledge is power
        created += fav(velmaAcct, PLACE, museum, base.plus(10, ChronoUnit.HOURS));

        // Shaggy & Scooby: food is life
        created += fav(shaggyAcct, PLACE, maltShop, base.plus(10, ChronoUnit.HOURS));
        created += fav(shaggyAcct, PLACE, snackStand, base.plus(11, ChronoUnit.HOURS));
        created += fav(scoobyAcct, PLACE, snackStand, base.plus(10, ChronoUnit.HOURS));
        created += fav(scoobyAcct, PLACE, maltShop, base.plus(11, ChronoUnit.HOURS));

        // Dylan's favorite: Cafe Wha? (where he got his start)
        created += fav(dylanAcct, PLACE, cafeWha, base.plus(12, ChronoUnit.HOURS));

        // Baez's favorite: Village Vanguard (her spiritual stage)
        created += fav(baezAcct, PLACE, villageVanguard, base.plus(12, ChronoUnit.HOURS));

        // Van Ronk's favorites: the tavern where he held court
        created += fav(vanronkAcct, PLACE, whiteHorse, base.plus(12, ChronoUnit.HOURS));
        created += fav(vanronkAcct, PLACE, washingtonPark, base.plus(13, ChronoUnit.HOURS));

        // Ginsberg's favorite: White Horse Tavern — literary gatherings
        created += fav(ginsbergAcct, PLACE, whiteHorse, base.plus(12, ChronoUnit.HOURS));

        // Kerouac's favorites: the bars that fueled the Beat movement
        created += fav(kerouacAcct, PLACE, whiteHorse, base.plus(12, ChronoUnit.HOURS));
        created += fav(kerouacAcct, PLACE, bitterEnd, base.plus(13, ChronoUnit.HOURS));

        // Uri's favorite: his startup workspace
        created += fav(uriAcct, PLACE, garageVC, base.plus(14, ChronoUnit.HOURS));
        created += fav(uriAcct, PLACE, techStartHub, base.plus(15, ChronoUnit.HOURS));

        // John & Jane bookmark memorable places
        created += fav(johndoeAcct, PLACE, cafeWha, base.plus(16, ChronoUnit.HOURS));
        created += fav(johndoeAcct, PLACE, beach, base.plus(17, ChronoUnit.HOURS));
        created += fav(janesmithAcct, PLACE, villageVanguard, base.plus(16, ChronoUnit.HOURS));
        created += fav(janesmithAcct, PLACE, museum, base.plus(17, ChronoUnit.HOURS));

        // =====================================================================
        // EVENT favorites — the can't-miss events for each character
        // =====================================================================

        // Fred: his own mystery night is his pride
        created += fav(fredAcct, EVENT, mysteryNight, base.plus(18, ChronoUnit.HOURS));
        created += fav(fredAcct, EVENT, la2028, base.plus(19, ChronoUnit.HOURS));

        // Daphne: food & fun
        created += fav(daphneAcct, EVENT, foodFest, base.plus(18, ChronoUnit.HOURS));

        // Velma: the intellectual events
        created += fav(velmaAcct, EVENT, la2028, base.plus(18, ChronoUnit.HOURS));

        // Shaggy & Scooby: food festival, obviously
        created += fav(shaggyAcct, EVENT, foodFest, base.plus(18, ChronoUnit.HOURS));
        created += fav(scoobyAcct, EVENT, foodFest, base.plus(18, ChronoUnit.HOURS));

        // Dylan: his folk night performance
        created += fav(dylanAcct, EVENT, folkNight, base.plus(20, ChronoUnit.HOURS));
        created += fav(dylanAcct, EVENT, folkRevival, base.plus(21, ChronoUnit.HOURS));

        // Baez: her own live show
        created += fav(baezAcct, EVENT, baezLive, base.plus(20, ChronoUnit.HOURS));
        created += fav(baezAcct, EVENT, washSqFolk, base.plus(21, ChronoUnit.HOURS));

        // Van Ronk: the folk festivals he organized
        created += fav(vanronkAcct, EVENT, washSqFolk, base.plus(20, ChronoUnit.HOURS));
        created += fav(vanronkAcct, EVENT, folkRevival, base.plus(21, ChronoUnit.HOURS));

        // Ginsberg: Beat poetry night — his magnum opus
        created += fav(ginsbergAcct, EVENT, howlPoetry, base.plus(22, ChronoUnit.HOURS));

        // Kerouac: the literary circle
        created += fav(kerouacAcct, EVENT, beatLiterary, base.plus(22, ChronoUnit.HOURS));

        // Uri: his keynote is his signature event
        created += fav(uriAcct, EVENT, keynote, base.plus(23, ChronoUnit.HOURS));
        created += fav(uriAcct, EVENT, startupWeek, base.plus(24, ChronoUnit.HOURS));

        // John & Jane: big headline events
        created += fav(johndoeAcct, EVENT, la2028, base.plus(25, ChronoUnit.HOURS));
        created += fav(johndoeAcct, EVENT, folkRevival, base.plus(26, ChronoUnit.HOURS));
        created += fav(janesmithAcct, EVENT, la2028, base.plus(25, ChronoUnit.HOURS));
        created += fav(janesmithAcct, EVENT, howlPoetry, base.plus(26, ChronoUnit.HOURS));
        created += fav(janesmithAcct, EVENT, beachBonfire, base.plus(27, ChronoUnit.HOURS));

        // =====================================================================
        // MARVEL — Spider-Man / Avengers favorites
        // =====================================================================

        // Peter & friends — tight-knit bond
        created += fav(peterAcct, PERSON, mj, base.plus(28, ChronoUnit.HOURS));
        created += fav(peterAcct, PERSON, ned, base.plus(29, ChronoUnit.HOURS));
        created += fav(peterAcct, PERSON, tony, base.plus(30, ChronoUnit.HOURS));
        created += fav(mjAcct, PERSON, peter, base.plus(28, ChronoUnit.HOURS));
        created += fav(nedAcct, PERSON, peter, base.plus(29, ChronoUnit.HOURS));

        // Avengers — mutual respect
        created += fav(tonyAcct, PERSON, peter, base.plus(31, ChronoUnit.HOURS));
        created += fav(tonyAcct, PERSON, steve, base.plus(32, ChronoUnit.HOURS));
        created += fav(steveAcct, PERSON, natasha, base.plus(31, ChronoUnit.HOURS));
        created += fav(natashaAcct, PERSON, steve, base.plus(31, ChronoUnit.HOURS));

        // Marvel places
        created += fav(peterAcct, PLACE, dailyBugle, base.plus(33, ChronoUnit.HOURS));
        created += fav(peterAcct, PLACE, midtownSchool, base.plus(34, ChronoUnit.HOURS));
        created += fav(mjAcct, PLACE, midtownSchool, base.plus(33, ChronoUnit.HOURS));
        created += fav(nedAcct, PLACE, midtownSchool, base.plus(33, ChronoUnit.HOURS));
        created += fav(tonyAcct, PLACE, starkTower, base.plus(35, ChronoUnit.HOURS));
        created += fav(steveAcct, PLACE, avengersCompound, base.plus(35, ChronoUnit.HOURS));
        created += fav(natashaAcct, PLACE, shieldHQ, base.plus(36, ChronoUnit.HOURS));

        // Cross-universe place favorites
        created += fav(uriAcct, PLACE, starkTower, base.plus(37, ChronoUnit.HOURS));
        created += fav(johndoeAcct, PLACE, starkTower, base.plus(38, ChronoUnit.HOURS));

        // Marvel events
        created += fav(peterAcct, EVENT, starkExpo, base.plus(39, ChronoUnit.HOURS));
        created += fav(peterAcct, EVENT, scienceFair, base.plus(40, ChronoUnit.HOURS));
        created += fav(mjAcct, EVENT, scienceFair, base.plus(39, ChronoUnit.HOURS));
        created += fav(nedAcct, EVENT, starkExpo, base.plus(40, ChronoUnit.HOURS));
        created += fav(tonyAcct, EVENT, starkExpo, base.plus(41, ChronoUnit.HOURS));
        created += fav(steveAcct, EVENT, avengersTraining, base.plus(41, ChronoUnit.HOURS));
        created += fav(natashaAcct, EVENT, shieldBriefing, base.plus(42, ChronoUnit.HOURS));
        created += fav(uriAcct, EVENT, starkExpo, base.plus(43, ChronoUnit.HOURS));

        if (created > 0) {
            logger.info("Created {} new test favorite(s)", created);
        } else {
            logger.info("All test favorites already exist or prerequisites missing");
        }
    }

    // ── helper: create favorite for a PERSON target ────────────────────────
    private int fav(Account follower, String targetType, Person target, Instant at) {
        if (follower == null || target == null) return 0;
        return saveFavorite(follower.getId(), targetType, target.getId(), at,
                "person @" + target.getAliasName());
    }

    // ── helper: create favorite for a PLACE target ─────────────────────────
    private int fav(Account follower, String targetType, Place target, Instant at) {
        if (follower == null || target == null) return 0;
        return saveFavorite(follower.getId(), targetType, target.getId(), at,
                "place @" + target.getAliasName());
    }

    // ── helper: create favorite for an EVENT target ────────────────────────
    private int fav(Account follower, String targetType, Event target, Instant at) {
        if (follower == null || target == null) return 0;
        return saveFavorite(follower.getId(), targetType, target.getId(), at,
                "event @" + target.getAliasName());
    }

    private int saveFavorite(UUID followerId, String targetType, UUID targetId, Instant at, String label) {
        if (favoriteRepository.findByFollowerIdAndTargetTypeAndTargetId(followerId, targetType, targetId).isPresent()) {
            return 0;
        }
        var entity = new FavoriteEntity();
        entity.setFollowerId(followerId);
        entity.setTargetType(targetType);
        entity.setTargetId(targetId);
        entity.setCreatedAt(at);
        favoriteRepository.save(entity);
        logger.info("Favorite created: {} → {}", followerId, label);
        return 1;
    }

    private Account account(String username) {
        return accountRepository.findByUsername(username).orElse(null);
    }

    private Person person(String alias) {
        return personRepository.findByAliasName(alias).orElse(null);
    }

    private Place place(String alias) {
        return placeRepository.findByAliasName(alias).orElse(null);
    }

    private Event event(String alias) {
        return eventRepository.findByAliasName(alias).orElse(null);
    }
}
