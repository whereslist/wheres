package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.model.AudienceType;
import com.wheres.api.post.domain.model.PostStatus;
import com.wheres.api.post.domain.repository.PostRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Component
@Profile("dev")
@Order(9)
public class DevPostInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevPostInitializer.class);

    private final PostRepository postRepository;
    private final AccountRepository accountRepository;
    private final PersonRepository personRepository;
    private final PlaceRepository placeRepository;

    public DevPostInitializer(PostRepository postRepository,
                              AccountRepository accountRepository,
                              PersonRepository personRepository,
                              PlaceRepository placeRepository) {
        this.postRepository = postRepository;
        this.accountRepository = accountRepository;
        this.personRepository = personRepository;
        this.placeRepository = placeRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Checking test posts...");

        Account shaggyAccount  = accountRepository.findByUsername("shaggy@mysterymachine.com").orElse(null);
        Account velmaAccount   = accountRepository.findByUsername("velma@mysterymachine.com").orElse(null);
        Account fredAccount    = accountRepository.findByUsername("fred@mysterymachine.com").orElse(null);
        Account dylanAccount   = accountRepository.findByUsername("bobdylan@greenwich.com").orElse(null);
        Account peterAccount   = accountRepository.findByUsername("peter@dailybugle.com").orElse(null);
        Account tonyAccount    = accountRepository.findByUsername("tony@starkindustries.com").orElse(null);
        Account steveAccount   = accountRepository.findByUsername("steve@avengers.org").orElse(null);
        Account johndoeAccount = accountRepository.findByUsername("johndoe@email.com").orElse(null);
        Account uriAccount     = accountRepository.findByUsername("uri@levine.vc").orElse(null);
        Account baezAccount    = accountRepository.findByUsername("joanbaez@greenwich.com").orElse(null);

        Place maltShop   = placeRepository.findByAliasName("themaltshop").orElse(null);
        Place cafeWha    = placeRepository.findByAliasName("cafewha").orElse(null);
        Place beach      = placeRepository.findByAliasName("crystalcovebeach").orElse(null);
        Place museum     = placeRepository.findByAliasName("crystalcovemuseum").orElse(null);
        Place townSquare = placeRepository.findByAliasName("crystalcovesquare").orElse(null);

        int created = 0;

        // ── NEIGHBORHOOD posts ───────────────────────────────────────────

        // Shaggy — spotted at the Malt Shop
        if (shaggyAccount != null) {
            created += createPost(shaggyAccount.getId(),
                    "post-shaggy-maltshop01",
                    "Like, you guys have GOT to try the new triple-decker sandwich at &themaltshop! "
                            + "Three layers of cheese, pickles, and Scooby Snacks on top. Scoob gave it two paws up. "
                            + "We've been here since lunch and... we're still eating. Zoinks!",
                    AudienceType.NEIGHBORHOOD,
                    maltShop,
                    null,
                    List.of("themaltshop"),
                    hoursAgo(3));
        }

        // Velma — found something at the museum
        if (velmaAccount != null) {
            created += createPost(velmaAccount.getId(),
                    "post-velma-museum01",
                    "Just catalogued a fascinating new artifact at &crystalcovemuseum — a 17th century maritime compass "
                            + "with mysterious engravings. Could be linked to the Crystal Cove pirate legend. "
                            + "Anyone interested in local maritime history should come check it out this week!",
                    AudienceType.NEIGHBORHOOD,
                    museum,
                    List.of("crystalcovemuseum"),
                    List.of("crystalcovemuseum"),
                    hoursAgo(8));
        }

        // Fred — organizing beach cleanup
        if (fredAccount != null) {
            created += createPost(fredAccount.getId(),
                    "post-fred-beach01",
                    "Gang, I found some suspicious footprints at &crystalcovebeach this morning. "
                            + "Probably nothing... but just in case, I've set up a few traps near the pier. "
                            + "Also, who's up for a beach cleanup this Saturday? Let's keep Crystal Cove beautiful!",
                    AudienceType.NEIGHBORHOOD,
                    beach,
                    null,
                    List.of("crystalcovebeach"),
                    hoursAgo(12));
        }

        // Peter — neighborhood post from NYC
        if (peterAccount != null) {
            created += createPost(peterAccount.getId(),
                    "post-peter-nyc01",
                    "The sunset from the Brooklyn Bridge today was absolutely incredible. "
                            + "Got a few great shots — the light hitting the skyline was perfect. "
                            + "Sometimes this city just stops you in your tracks. #NYC",
                    AudienceType.NEIGHBORHOOD,
                    null,
                    null,
                    null,
                    hoursAgo(5));
        }

        // Tony — showing off
        if (tonyAccount != null) {
            created += createPost(tonyAccount.getId(),
                    "post-tony-workshop01",
                    "Just finished calibrating the new propulsion system. It's 40% more efficient "
                            + "and 200% more stylish. &steveRogers still uses a bicycle. "
                            + "Who wants a demo flight? First one's on me. (Liability waiver required.)",
                    AudienceType.NEIGHBORHOOD,
                    null,
                    null,
                    List.of("steveRogers"),
                    hoursAgo(6));
        }

        // Steve — wholesome neighborhood post
        if (steveAccount != null) {
            created += createPost(steveAccount.getId(),
                    "post-steve-brooklyn01",
                    "Spent the morning sketching at Prospect Park. There's something about the way the light "
                            + "filters through the trees in the morning that reminds me of... well, simpler times. "
                            + "If you see a guy with a sketchbook and a coffee, that's me. Say hi!",
                    AudienceType.NEIGHBORHOOD,
                    null,
                    null,
                    null,
                    hoursAgo(18));
        }

        // Bob Dylan — at Cafe Wha
        if (dylanAccount != null) {
            created += createPost(dylanAccount.getId(),
                    "post-dylan-cafewha01",
                    "The times they are a-changin' — but &cafewha still serves the same strong coffee. "
                            + "Sat in the corner booth and played a few new songs for whoever wanted to listen. "
                            + "Some nights this place feels exactly like it did in '61. "
                            + "Thanks to everyone who stayed late.",
                    AudienceType.NEIGHBORHOOD,
                    cafeWha,
                    null,
                    List.of("cafewha"),
                    daysAgo(1));
        }

        // ── FOLLOWERS posts ──────────────────────────────────────────────

        // Velma — personal update for followers
        if (velmaAccount != null) {
            created += createPost(velmaAccount.getId(),
                    "post-velma-personal01",
                    "Finally finished reading all 847 pages of 'Advanced Cryptographic Methods in Ancient Texts'. "
                            + "My review: jinkies, it was dense. But chapter 14 on substitution ciphers in Mayan codices? "
                            + "Absolutely brilliant. Highly recommend for fellow mystery enthusiasts.",
                    AudienceType.FOLLOWERS,
                    null,
                    null,
                    null,
                    daysAgo(2));
        }

        // Shaggy — personal update
        if (shaggyAccount != null) {
            created += createPost(shaggyAccount.getId(),
                    "post-shaggy-food01",
                    "Scoob and I just broke our personal record — 47 pancakes in one sitting. "
                            + "Like, I know what you're thinking, but hear me out: we had a light breakfast. "
                            + "Anyway, if anyone has a good recipe for stomach ache tea, DM me. "
                            + "Asking for a friend. The friend is me.",
                    AudienceType.FOLLOWERS,
                    null,
                    null,
                    null,
                    hoursAgo(1));
        }

        // Joan Baez — music post
        if (baezAccount != null) {
            created += createPost(baezAccount.getId(),
                    "post-baez-music01",
                    "Been working on a new arrangement of 'Diamonds & Rust' for solo acoustic. "
                            + "Sometimes stripping a song down to its bones reveals things you missed. "
                            + "Playing it at &cafewha this Friday if anyone wants to hear the work in progress.",
                    AudienceType.FOLLOWERS,
                    cafeWha,
                    null,
                    List.of("cafewha"),
                    daysAgo(1));
        }

        // John Doe — neighborhood post
        if (johndoeAccount != null) {
            created += createPost(johndoeAccount.getId(),
                    "post-johndoe-queens01",
                    "Discovered an amazing bakery in Astoria today — fresh pão de queijo that tastes "
                            + "exactly like the ones from Minas Gerais. If you're a fellow Brazilian in Queens, "
                            + "you NEED to check this place out. I almost cried. No exaggeration.",
                    AudienceType.NEIGHBORHOOD,
                    null,
                    null,
                    null,
                    hoursAgo(4));
        }

        // Uri — startup world
        if (uriAccount != null) {
            created += createPost(uriAccount.getId(),
                    "post-uri-startups01",
                    "Reminder to founders: fall in love with the problem, not the solution. "
                            + "Met three teams this week building features nobody asked for. "
                            + "Talk to your users. Then talk to them again. Then build.",
                    AudienceType.FOLLOWERS,
                    null,
                    null,
                    null,
                    daysAgo(3));
        }

        // Fred — town square event
        if (fredAccount != null) {
            created += createPost(fredAccount.getId(),
                    "post-fred-townsquare01",
                    "Great turnout at the &crystalcovesquare mystery night! We unmasked three villains "
                            + "(all were Old Man Jenkins in different costumes, as usual). "
                            + "Thanks to everyone who came out. Next month's theme: underwater mysteries!",
                    AudienceType.NEIGHBORHOOD,
                    townSquare,
                    null,
                    List.of("crystalcovesquare"),
                    daysAgo(4));
        }

        if (created > 0) {
            logger.info("Created {} new test post(s)", created);
        } else {
            logger.info("All test posts already exist");
        }
    }

    private int createPost(UUID ownerAccountId,
                           String slug,
                           String content,
                           AudienceType audienceType,
                           Place place,
                           List<String> photoSeedAliases,
                           List<String> mentionedAliasNames,
                           Instant createdAt) {
        if (postRepository.findBySlug(slug).isPresent()) return 0;

        Person person = personRepository.findByAccountId(ownerAccountId).orElse(null);
        if (person == null) return 0;
        Alias ownerAlias = person.getAlias();

        Post post = new Post(
                null,
                slug,
                ownerAccountId,
                ownerAlias,
                content,
                audienceType,
                PostStatus.ACTIVE,
                place,
                null,
                null,
                mentionedAliasNames,
                createdAt,
                createdAt,
                0L,
                0L,
                0L
        );

        Post saved = postRepository.save(post);

        // Move seed photos from local/uploads/posts/{slug}/photos → local/uploads/posts/{id}/photos
        List<String> photoUrls = DevSeedFileHelper.moveAliasFilesToId("posts", slug, saved.getId(), "photos");
        if (!photoUrls.isEmpty()) {
            saved.setPhotoUrls(photoUrls);
            postRepository.save(saved);
        }

        logger.info("Created test post: '{}' (@{}) [{}] with {} photo(s)",
                slug, person.getAliasName(), audienceType, photoUrls.size());
        return 1;
    }

    private Instant hoursAgo(int hours) {
        return Instant.now().minus(hours, ChronoUnit.HOURS);
    }

    private Instant daysAgo(int days) {
        return Instant.now().minus(days, ChronoUnit.DAYS);
    }
}
