package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.follow.infrastructure.persistence.FollowEntity;
import com.wheres.api.follow.infrastructure.persistence.SpringDataFollowRepository;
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
 * Seeds follow relationships between dev persons, places and events.
 * <p>
 * Runs after reviews ({@code @Order(7)}) so every entity already exists.
 * Each follow is idempotent — skipped when a row with the same
 * (followerId, targetType, targetId) already exists.
 *
 * @author DevSeed
 * @since 1.0
 */
@Component
@Profile("dev")
@Order(7)
public class DevFollowDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevFollowDataInitializer.class);

    private static final String PERSON = "PERSON";
    private static final String PLACE  = "PLACE";
    private static final String EVENT  = "EVENT";

    private final AccountRepository accountRepository;
    private final PersonRepository personRepository;
    private final PlaceRepository placeRepository;
    private final EventRepository eventRepository;
    private final SpringDataFollowRepository followRepository;

    public DevFollowDataInitializer(AccountRepository accountRepository,
                                    PersonRepository personRepository,
                                    PlaceRepository placeRepository,
                                    EventRepository eventRepository,
                                    SpringDataFollowRepository followRepository) {
        this.accountRepository = accountRepository;
        this.personRepository = personRepository;
        this.placeRepository = placeRepository;
        this.eventRepository = eventRepository;
        this.followRepository = followRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Checking test follows...");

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

        // Marvel accounts
        Account peterAcct    = account("peter@dailybugle.com");
        Account mjAcct       = account("mj@midtown.edu");
        Account nedAcct      = account("ned@midtown.edu");
        Account tonyAcct     = account("tony@starkindustries.com");
        Account steveAcct    = account("steve@avengers.org");
        Account natashaAcct  = account("natasha@avengers.org");

        // ── Load persons (target for PERSON follows) ───────────────────────────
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
        Person johndoe  = person("johndoe");
        Person janesmith = person("janesmith");

        // Marvel persons
        Person peter    = person("peterparker");
        Person mj       = person("mjwatson");
        Person ned      = person("nedleeds");
        Person tony     = person("tonystark");
        Person steve    = person("steverogers");
        Person natasha  = person("natasharomanoff");

        // ── Load places (target for PLACE follows) ─────────────────────────────
        Place mysteryInc       = place("mysteryinc");
        Place maltShop         = place("themaltshop");
        Place creepyMansion    = place("creepymansion");
        Place museum           = place("crystalcovemuseum");
        Place snackStand       = place("scoobyssnackstand");
        Place beach            = place("crystalcovebeach");
        Place spookyForest     = place("spookyforest");
        Place mysteryMachine   = place("mysterymachine");
        Place square           = place("crystalcovesquare");
        Place cafeWha          = place("cafewha");
        Place bitterEnd        = place("bitterend");
        Place whiteHorse       = place("whitehorsetavern");
        Place washingtonPark   = place("washingtonsquarepark");
        Place villageVanguard  = place("villagevanguard");
        Place garageVC         = place("garagevcnyc");
        Place techStartHub     = place("techstarthubnyc");

        // Marvel places
        Place starkTower       = place("starktower");
        Place dailyBugle       = place("dailybugle");
        Place avengersCompound = place("avengerscompound");
        Place midtownSchool    = place("midtownschooloftech");
        Place shieldHQ         = place("shieldheadquarters");

        // ── Load events (target for EVENT follows) ─────────────────────────────
        Event mysteryNight     = event("mysterynightatmuseum");
        Event scoobyMeetup     = event("scoobyfanmeetup");
        Event mansionInvest    = event("mansioninvestigation");
        Event virtualWorkshop  = event("virtualmysteryworkshop");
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
        Event wazeLessons      = event("wazelessonslive");
        Event pitchNight       = event("pitchnighturi");

        // Marvel events
        Event starkExpo        = event("starkexpolive");
        Event spideyPresser    = event("spideyphotopresser");
        Event avengersTraining = event("avengerstrainingday");
        Event spideyQA         = event("friendlyneighborhoodqa");
        Event scienceFair      = event("midtownsciencefair");
        Event shieldBriefing   = event("shieldsecuritybriefing");

        int created = 0;
        Instant base = Instant.now().minus(30, ChronoUnit.DAYS);

        // =====================================================================
        // PERSON follows — Mystery Inc. gang follow each other
        // =====================================================================
        created += follow(fredAcct, PERSON, daphne, base.plus(1, ChronoUnit.HOURS));
        created += follow(fredAcct, PERSON, velma, base.plus(2, ChronoUnit.HOURS));
        created += follow(fredAcct, PERSON, shaggy, base.plus(3, ChronoUnit.HOURS));
        created += follow(fredAcct, PERSON, scooby, base.plus(4, ChronoUnit.HOURS));

        created += follow(daphneAcct, PERSON, fred, base.plus(1, ChronoUnit.HOURS));
        created += follow(daphneAcct, PERSON, velma, base.plus(5, ChronoUnit.HOURS));
        created += follow(daphneAcct, PERSON, shaggy, base.plus(6, ChronoUnit.HOURS));
        created += follow(daphneAcct, PERSON, scooby, base.plus(7, ChronoUnit.HOURS));

        created += follow(velmaAcct, PERSON, fred, base.plus(2, ChronoUnit.HOURS));
        created += follow(velmaAcct, PERSON, daphne, base.plus(8, ChronoUnit.HOURS));
        created += follow(velmaAcct, PERSON, shaggy, base.plus(9, ChronoUnit.HOURS));

        created += follow(shaggyAcct, PERSON, fred, base.plus(3, ChronoUnit.HOURS));
        created += follow(shaggyAcct, PERSON, scooby, base.plus(10, ChronoUnit.HOURS));
        created += follow(shaggyAcct, PERSON, velma, base.plus(11, ChronoUnit.HOURS));

        created += follow(scoobyAcct, PERSON, shaggy, base.plus(4, ChronoUnit.HOURS));
        created += follow(scoobyAcct, PERSON, fred, base.plus(12, ChronoUnit.HOURS));

        // Greenwich Village artists follow each other
        created += follow(dylanAcct, PERSON, baez, base.plus(5, ChronoUnit.HOURS));
        created += follow(dylanAcct, PERSON, vanronk, base.plus(6, ChronoUnit.HOURS));
        created += follow(dylanAcct, PERSON, ginsberg, base.plus(7, ChronoUnit.HOURS));
        created += follow(dylanAcct, PERSON, kerouac, base.plus(8, ChronoUnit.HOURS));

        created += follow(baezAcct, PERSON, dylan, base.plus(5, ChronoUnit.HOURS));
        created += follow(baezAcct, PERSON, vanronk, base.plus(9, ChronoUnit.HOURS));
        created += follow(baezAcct, PERSON, ginsberg, base.plus(10, ChronoUnit.HOURS));

        created += follow(vanronkAcct, PERSON, dylan, base.plus(6, ChronoUnit.HOURS));
        created += follow(vanronkAcct, PERSON, baez, base.plus(11, ChronoUnit.HOURS));
        created += follow(vanronkAcct, PERSON, kerouac, base.plus(12, ChronoUnit.HOURS));

        created += follow(ginsbergAcct, PERSON, kerouac, base.plus(7, ChronoUnit.HOURS));
        created += follow(ginsbergAcct, PERSON, dylan, base.plus(13, ChronoUnit.HOURS));
        created += follow(ginsbergAcct, PERSON, vanronk, base.plus(14, ChronoUnit.HOURS));

        created += follow(kerouacAcct, PERSON, ginsberg, base.plus(8, ChronoUnit.HOURS));
        created += follow(kerouacAcct, PERSON, dylan, base.plus(15, ChronoUnit.HOURS));

        // Cross-universe: Uri follows tech-adjacent & cultural figures
        created += follow(uriAcct, PERSON, dylan, base.plus(16, ChronoUnit.HOURS));
        created += follow(uriAcct, PERSON, velma, base.plus(17, ChronoUnit.HOURS));
        created += follow(uriAcct, PERSON, fred, base.plus(18, ChronoUnit.HOURS));

        // John & Jane follow popular people
        created += follow(johndoeAcct, PERSON, fred, base.plus(19, ChronoUnit.HOURS));
        created += follow(johndoeAcct, PERSON, dylan, base.plus(20, ChronoUnit.HOURS));
        created += follow(johndoeAcct, PERSON, uri, base.plus(21, ChronoUnit.HOURS));
        created += follow(johndoeAcct, PERSON, baez, base.plus(22, ChronoUnit.HOURS));

        created += follow(janesmithAcct, PERSON, velma, base.plus(19, ChronoUnit.HOURS));
        created += follow(janesmithAcct, PERSON, daphne, base.plus(20, ChronoUnit.HOURS));
        created += follow(janesmithAcct, PERSON, dylan, base.plus(21, ChronoUnit.HOURS));
        created += follow(janesmithAcct, PERSON, uri, base.plus(22, ChronoUnit.HOURS));
        created += follow(janesmithAcct, PERSON, scooby, base.plus(23, ChronoUnit.HOURS));

        // =====================================================================
        // PLACE follows — characters follow places from their universe
        // =====================================================================

        // Scooby gang → Crystal Cove places
        created += follow(fredAcct, PLACE, mysteryInc, base.plus(24, ChronoUnit.HOURS));
        created += follow(fredAcct, PLACE, beach, base.plus(25, ChronoUnit.HOURS));
        created += follow(fredAcct, PLACE, museum, base.plus(26, ChronoUnit.HOURS));
        created += follow(daphneAcct, PLACE, mysteryInc, base.plus(24, ChronoUnit.HOURS));
        created += follow(daphneAcct, PLACE, maltShop, base.plus(27, ChronoUnit.HOURS));
        created += follow(velmaAcct, PLACE, museum, base.plus(26, ChronoUnit.HOURS));
        created += follow(velmaAcct, PLACE, creepyMansion, base.plus(28, ChronoUnit.HOURS));
        created += follow(velmaAcct, PLACE, spookyForest, base.plus(29, ChronoUnit.HOURS));
        created += follow(shaggyAcct, PLACE, maltShop, base.plus(27, ChronoUnit.HOURS));
        created += follow(shaggyAcct, PLACE, snackStand, base.plus(30, ChronoUnit.HOURS));
        created += follow(shaggyAcct, PLACE, beach, base.plus(25, ChronoUnit.HOURS));
        created += follow(scoobyAcct, PLACE, snackStand, base.plus(30, ChronoUnit.HOURS));
        created += follow(scoobyAcct, PLACE, maltShop, base.plus(27, ChronoUnit.HOURS));

        // Greenwich Village artists → Village venues
        created += follow(dylanAcct, PLACE, cafeWha, base.plus(31, ChronoUnit.HOURS));
        created += follow(dylanAcct, PLACE, bitterEnd, base.plus(32, ChronoUnit.HOURS));
        created += follow(dylanAcct, PLACE, washingtonPark, base.plus(33, ChronoUnit.HOURS));
        created += follow(baezAcct, PLACE, villageVanguard, base.plus(31, ChronoUnit.HOURS));
        created += follow(baezAcct, PLACE, cafeWha, base.plus(34, ChronoUnit.HOURS));
        created += follow(baezAcct, PLACE, washingtonPark, base.plus(35, ChronoUnit.HOURS));
        created += follow(vanronkAcct, PLACE, whiteHorse, base.plus(31, ChronoUnit.HOURS));
        created += follow(vanronkAcct, PLACE, cafeWha, base.plus(36, ChronoUnit.HOURS));
        created += follow(vanronkAcct, PLACE, washingtonPark, base.plus(37, ChronoUnit.HOURS));
        created += follow(ginsbergAcct, PLACE, cafeWha, base.plus(38, ChronoUnit.HOURS));
        created += follow(ginsbergAcct, PLACE, whiteHorse, base.plus(39, ChronoUnit.HOURS));
        created += follow(kerouacAcct, PLACE, whiteHorse, base.plus(40, ChronoUnit.HOURS));
        created += follow(kerouacAcct, PLACE, bitterEnd, base.plus(41, ChronoUnit.HOURS));

        // Uri → Tech / startup hubs
        created += follow(uriAcct, PLACE, garageVC, base.plus(42, ChronoUnit.HOURS));
        created += follow(uriAcct, PLACE, techStartHub, base.plus(43, ChronoUnit.HOURS));
        created += follow(uriAcct, PLACE, whiteHorse, base.plus(44, ChronoUnit.HOURS));

        // John & Jane discover places
        created += follow(johndoeAcct, PLACE, cafeWha, base.plus(45, ChronoUnit.HOURS));
        created += follow(johndoeAcct, PLACE, beach, base.plus(46, ChronoUnit.HOURS));
        created += follow(johndoeAcct, PLACE, garageVC, base.plus(47, ChronoUnit.HOURS));
        created += follow(janesmithAcct, PLACE, villageVanguard, base.plus(45, ChronoUnit.HOURS));
        created += follow(janesmithAcct, PLACE, museum, base.plus(46, ChronoUnit.HOURS));
        created += follow(janesmithAcct, PLACE, maltShop, base.plus(47, ChronoUnit.HOURS));

        // =====================================================================
        // EVENT follows — characters follow events they'd logically attend
        // =====================================================================

        // Scooby gang → mystery & Crystal Cove events + Olympics
        created += follow(fredAcct, EVENT, mysteryNight, base.plus(48, ChronoUnit.HOURS));
        created += follow(fredAcct, EVENT, beachBonfire, base.plus(49, ChronoUnit.HOURS));
        created += follow(fredAcct, EVENT, la2028, base.plus(50, ChronoUnit.HOURS));
        created += follow(daphneAcct, EVENT, mysteryNight, base.plus(48, ChronoUnit.HOURS));
        created += follow(daphneAcct, EVENT, foodFest, base.plus(51, ChronoUnit.HOURS));
        created += follow(velmaAcct, EVENT, mansionInvest, base.plus(52, ChronoUnit.HOURS));
        created += follow(velmaAcct, EVENT, virtualWorkshop, base.plus(53, ChronoUnit.HOURS));
        created += follow(velmaAcct, EVENT, la2028, base.plus(54, ChronoUnit.HOURS));
        created += follow(shaggyAcct, EVENT, scoobyMeetup, base.plus(55, ChronoUnit.HOURS));
        created += follow(shaggyAcct, EVENT, foodFest, base.plus(56, ChronoUnit.HOURS));
        created += follow(scoobyAcct, EVENT, scoobyMeetup, base.plus(55, ChronoUnit.HOURS));
        created += follow(scoobyAcct, EVENT, foodFest, base.plus(56, ChronoUnit.HOURS));

        // Greenwich Village artists → folk & literary events
        created += follow(dylanAcct, EVENT, folkRevival, base.plus(57, ChronoUnit.HOURS));
        created += follow(dylanAcct, EVENT, folkNight, base.plus(58, ChronoUnit.HOURS));
        created += follow(dylanAcct, EVENT, washSqFolk, base.plus(59, ChronoUnit.HOURS));
        created += follow(baezAcct, EVENT, folkRevival, base.plus(57, ChronoUnit.HOURS));
        created += follow(baezAcct, EVENT, baezLive, base.plus(60, ChronoUnit.HOURS));
        created += follow(baezAcct, EVENT, washSqFolk, base.plus(61, ChronoUnit.HOURS));
        created += follow(vanronkAcct, EVENT, folkRevival, base.plus(57, ChronoUnit.HOURS));
        created += follow(vanronkAcct, EVENT, folkNight, base.plus(62, ChronoUnit.HOURS));
        created += follow(vanronkAcct, EVENT, washSqFolk, base.plus(63, ChronoUnit.HOURS));
        created += follow(ginsbergAcct, EVENT, howlPoetry, base.plus(64, ChronoUnit.HOURS));
        created += follow(ginsbergAcct, EVENT, beatLiterary, base.plus(65, ChronoUnit.HOURS));
        created += follow(ginsbergAcct, EVENT, folkRevival, base.plus(66, ChronoUnit.HOURS));
        created += follow(kerouacAcct, EVENT, beatLiterary, base.plus(64, ChronoUnit.HOURS));
        created += follow(kerouacAcct, EVENT, howlPoetry, base.plus(67, ChronoUnit.HOURS));

        // Uri → startup / tech events
        created += follow(uriAcct, EVENT, startupWeek, base.plus(68, ChronoUnit.HOURS));
        created += follow(uriAcct, EVENT, keynote, base.plus(69, ChronoUnit.HOURS));
        created += follow(uriAcct, EVENT, wazeLessons, base.plus(70, ChronoUnit.HOURS));
        created += follow(uriAcct, EVENT, pitchNight, base.plus(71, ChronoUnit.HOURS));
        created += follow(uriAcct, EVENT, la2028, base.plus(72, ChronoUnit.HOURS));

        // John & Jane follow diverse events
        created += follow(johndoeAcct, EVENT, la2028, base.plus(73, ChronoUnit.HOURS));
        created += follow(johndoeAcct, EVENT, startupWeek, base.plus(74, ChronoUnit.HOURS));
        created += follow(johndoeAcct, EVENT, folkRevival, base.plus(75, ChronoUnit.HOURS));
        created += follow(janesmithAcct, EVENT, folkRevival, base.plus(73, ChronoUnit.HOURS));
        created += follow(janesmithAcct, EVENT, la2028, base.plus(74, ChronoUnit.HOURS));
        created += follow(janesmithAcct, EVENT, howlPoetry, base.plus(75, ChronoUnit.HOURS));
        created += follow(janesmithAcct, EVENT, mysteryNight, base.plus(76, ChronoUnit.HOURS));

        // =====================================================================
        // MARVEL — Spider-Man / Avengers follows
        // =====================================================================

        // Peter, MJ, Ned follow each other
        created += follow(peterAcct, PERSON, mj, base.plus(77, ChronoUnit.HOURS));
        created += follow(peterAcct, PERSON, ned, base.plus(78, ChronoUnit.HOURS));
        created += follow(peterAcct, PERSON, tony, base.plus(79, ChronoUnit.HOURS));
        created += follow(peterAcct, PERSON, steve, base.plus(80, ChronoUnit.HOURS));
        created += follow(mjAcct, PERSON, peter, base.plus(77, ChronoUnit.HOURS));
        created += follow(mjAcct, PERSON, ned, base.plus(81, ChronoUnit.HOURS));
        created += follow(nedAcct, PERSON, peter, base.plus(78, ChronoUnit.HOURS));
        created += follow(nedAcct, PERSON, mj, base.plus(82, ChronoUnit.HOURS));
        created += follow(nedAcct, PERSON, tony, base.plus(83, ChronoUnit.HOURS));

        // Avengers follow each other
        created += follow(tonyAcct, PERSON, peter, base.plus(84, ChronoUnit.HOURS));
        created += follow(tonyAcct, PERSON, steve, base.plus(85, ChronoUnit.HOURS));
        created += follow(tonyAcct, PERSON, natasha, base.plus(86, ChronoUnit.HOURS));
        created += follow(steveAcct, PERSON, tony, base.plus(85, ChronoUnit.HOURS));
        created += follow(steveAcct, PERSON, natasha, base.plus(87, ChronoUnit.HOURS));
        created += follow(steveAcct, PERSON, peter, base.plus(88, ChronoUnit.HOURS));
        created += follow(natashaAcct, PERSON, steve, base.plus(87, ChronoUnit.HOURS));
        created += follow(natashaAcct, PERSON, tony, base.plus(89, ChronoUnit.HOURS));
        created += follow(natashaAcct, PERSON, peter, base.plus(90, ChronoUnit.HOURS));

        // Cross-universe: existing characters follow Marvel characters
        created += follow(uriAcct, PERSON, tony, base.plus(91, ChronoUnit.HOURS));
        created += follow(johndoeAcct, PERSON, peter, base.plus(92, ChronoUnit.HOURS));
        created += follow(janesmithAcct, PERSON, natasha, base.plus(93, ChronoUnit.HOURS));

        // Marvel → places
        created += follow(peterAcct, PLACE, dailyBugle, base.plus(94, ChronoUnit.HOURS));
        created += follow(peterAcct, PLACE, midtownSchool, base.plus(95, ChronoUnit.HOURS));
        created += follow(peterAcct, PLACE, starkTower, base.plus(96, ChronoUnit.HOURS));
        created += follow(mjAcct, PLACE, midtownSchool, base.plus(94, ChronoUnit.HOURS));
        created += follow(nedAcct, PLACE, midtownSchool, base.plus(94, ChronoUnit.HOURS));
        created += follow(nedAcct, PLACE, starkTower, base.plus(97, ChronoUnit.HOURS));
        created += follow(tonyAcct, PLACE, starkTower, base.plus(96, ChronoUnit.HOURS));
        created += follow(tonyAcct, PLACE, avengersCompound, base.plus(98, ChronoUnit.HOURS));
        created += follow(steveAcct, PLACE, avengersCompound, base.plus(98, ChronoUnit.HOURS));
        created += follow(steveAcct, PLACE, starkTower, base.plus(99, ChronoUnit.HOURS));
        created += follow(natashaAcct, PLACE, shieldHQ, base.plus(100, ChronoUnit.HOURS));
        created += follow(natashaAcct, PLACE, avengersCompound, base.plus(101, ChronoUnit.HOURS));

        // Existing chars → Marvel places
        created += follow(uriAcct, PLACE, starkTower, base.plus(102, ChronoUnit.HOURS));
        created += follow(johndoeAcct, PLACE, starkTower, base.plus(103, ChronoUnit.HOURS));

        // Marvel → events
        created += follow(peterAcct, EVENT, starkExpo, base.plus(104, ChronoUnit.HOURS));
        created += follow(peterAcct, EVENT, scienceFair, base.plus(105, ChronoUnit.HOURS));
        created += follow(peterAcct, EVENT, spideyQA, base.plus(106, ChronoUnit.HOURS));
        created += follow(mjAcct, EVENT, scienceFair, base.plus(105, ChronoUnit.HOURS));
        created += follow(nedAcct, EVENT, scienceFair, base.plus(105, ChronoUnit.HOURS));
        created += follow(nedAcct, EVENT, starkExpo, base.plus(107, ChronoUnit.HOURS));
        created += follow(nedAcct, EVENT, spideyQA, base.plus(108, ChronoUnit.HOURS));
        created += follow(tonyAcct, EVENT, starkExpo, base.plus(104, ChronoUnit.HOURS));
        created += follow(tonyAcct, EVENT, scienceFair, base.plus(109, ChronoUnit.HOURS));
        created += follow(steveAcct, EVENT, avengersTraining, base.plus(110, ChronoUnit.HOURS));
        created += follow(steveAcct, EVENT, starkExpo, base.plus(111, ChronoUnit.HOURS));
        created += follow(natashaAcct, EVENT, avengersTraining, base.plus(110, ChronoUnit.HOURS));
        created += follow(natashaAcct, EVENT, shieldBriefing, base.plus(112, ChronoUnit.HOURS));

        // Existing chars → Marvel events
        created += follow(uriAcct, EVENT, starkExpo, base.plus(113, ChronoUnit.HOURS));
        created += follow(johndoeAcct, EVENT, starkExpo, base.plus(114, ChronoUnit.HOURS));
        created += follow(janesmithAcct, EVENT, scienceFair, base.plus(115, ChronoUnit.HOURS));

        if (created > 0) {
            logger.info("Created {} new test follow(s)", created);
        } else {
            logger.info("All test follows already exist or prerequisites missing");
        }
    }

    // ── helper: create follow for a PERSON target ──────────────────────────
    private int follow(Account follower, String targetType, Person target, Instant at) {
        if (follower == null || target == null) return 0;
        return saveFollow(follower.getId(), targetType, target.getId(), at,
                "person @" + target.getAliasName());
    }

    // ── helper: create follow for a PLACE target ───────────────────────────
    private int follow(Account follower, String targetType, Place target, Instant at) {
        if (follower == null || target == null) return 0;
        return saveFollow(follower.getId(), targetType, target.getId(), at,
                "place @" + target.getAliasName());
    }

    // ── helper: create follow for an EVENT target ──────────────────────────
    private int follow(Account follower, String targetType, Event target, Instant at) {
        if (follower == null || target == null) return 0;
        return saveFollow(follower.getId(), targetType, target.getId(), at,
                "event @" + target.getAliasName());
    }

    private int saveFollow(UUID followerId, String targetType, UUID targetId, Instant at, String label) {
        if (followRepository.findByFollowerIdAndTargetTypeAndTargetId(followerId, targetType, targetId).isPresent()) {
            return 0;
        }
        var entity = new FollowEntity();
        entity.setFollowerId(followerId);
        entity.setTargetType(targetType);
        entity.setTargetId(targetId);
        entity.setCreatedAt(at);
        followRepository.save(entity);
        logger.info("Follow created: {} → {}", followerId, label);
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
