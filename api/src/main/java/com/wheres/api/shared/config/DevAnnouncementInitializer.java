package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.model.AnnouncementStatus;
import com.wheres.api.announcement.domain.model.AnnouncementType;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.region.infrastructure.persistence.RegionEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.wheres.api.shared.feature.domain.entity.ContactInfo;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Component
@Profile("dev")
@Order(5)
public class DevAnnouncementInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevAnnouncementInitializer.class);

    @PersistenceContext
    private EntityManager em;

    private final AnnouncementRepository announcementRepository;
    private final AccountRepository accountRepository;
    private final PersonRepository personRepository;

    public DevAnnouncementInitializer(AnnouncementRepository announcementRepository,
                                      AccountRepository accountRepository,
                                      PersonRepository personRepository) {
        this.announcementRepository = announcementRepository;
        this.accountRepository = accountRepository;
        this.personRepository = personRepository;
    }

    private static final String USA = "USA";
    private static final String BRA = "BRA";
    private static final String US_CA = "US-CA";
    private static final String US_NY = "US-NY";
    private static final String BR_SP = "BR-SP";

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Checking test announcements...");

        Account fredAccount    = accountRepository.findByUsername("fred@mysterymachine.com").orElse(null);
        Account shaggyAccount  = accountRepository.findByUsername("shaggy@mysterymachine.com").orElse(null);
        Account velmaAccount   = accountRepository.findByUsername("velma@mysterymachine.com").orElse(null);
        Account dylanAccount   = accountRepository.findByUsername("bobdylan@greenwich.com").orElse(null);
        Account uriAccount     = accountRepository.findByUsername("uri@levine.vc").orElse(null);
        Account johndoeAccount = accountRepository.findByUsername("johndoe@email.com").orElse(null);
        Account peterAccount   = accountRepository.findByUsername("peter@dailybugle.com").orElse(null);
        Account tonyAccount    = accountRepository.findByUsername("tony@starkindustries.com").orElse(null);
        Account steveAccount   = accountRepository.findByUsername("steve@avengers.org").orElse(null);

        int created = 0;

        // ── LOOKING_FOR ─────────────────────────────────────────────────────

        // Velma — Looking for rare book
        if (velmaAccount != null) {
            created += create(velmaAccount.getId(),
                    "looking-for-rare-book-velma01",
                    "Looking for: 'Mysteries of the Ancient World' (1st edition)",
                    "I'm looking for the first edition of 'Mysteries of the Ancient World' by Dr. H. Blackwood. "
                            + "Need it for a research project. Will pay fair price. Please reach out if you have a copy or know someone who does.",
                    AnnouncementType.LOOKING_FOR,
                    USA, US_CA, new BigDecimal("33.5950"), new BigDecimal("-117.8311"), "Crystal Cove, CA, USA",
                    null, "velma@mysterymachine.com",
                    true, daysFromNow(45));
        }

        // Shaggy — Looking for food truck partner
        if (shaggyAccount != null) {
            created += create(shaggyAccount.getId(),
                    "looking-for-foodtruck-partner-shag01",
                    "Looking for a food truck partner!",
                    "I'm starting a gourmet sandwich food truck and need a partner who knows their way around a kitchen. "
                            + "You bring the cooking chops, I bring the appetite (and taste-testing expertise). "
                            + "Split 50/50. Crystal Cove area. Must love Scooby Snacks.",
                    AnnouncementType.LOOKING_FOR,
                    USA, US_CA, new BigDecimal("33.5950"), new BigDecimal("-117.8311"), "Crystal Cove, CA, USA",
                    "(949) 555-0102", null,
                    true, daysFromNow(30));
        }

        // John Doe — Looking for Portuguese tutor in SP
        if (johndoeAccount != null) {
            created += create(johndoeAccount.getId(),
                    "looking-for-english-tutor-jd01",
                    "Looking for English conversation tutor in New York",
                    "Need a fluent English speaker for weekly conversation practice. "
                            + "I'm intermediate level, looking to improve fluency for work. "
                            + "Flexible schedule, prefer in-person at a café in Long Island City or Astoria. "
                            + "Willing to exchange Portuguese lessons if interested!",
                    AnnouncementType.LOOKING_FOR,
                    USA, US_NY, new BigDecimal("40.7282"), new BigDecimal("-73.7949"), "Queens, New York, NY, USA",
                    "(718) 555-0001", null,
                    true, daysFromNow(60));
        }

        // ── OFFERING ────────────────────────────────────────────────────────

        // Bob Dylan — Offering free guitar lessons
        if (dylanAccount != null) {
            created += create(dylanAccount.getId(),
                    "offering-folk-guitar-lessons-bd01",
                    "Offering: Free folk guitar lessons for beginners",
                    "I've been playing for a while and want to pass it on. Offering free introductory folk guitar lessons "
                            + "for complete beginners. We'll start with basic chords, strumming patterns, and a few classic songs. "
                            + "Sessions at Café Wha? in Greenwich Village, Saturday mornings. Bring your own guitar.",
                    AnnouncementType.OFFERING,
                    USA, US_NY, new BigDecimal("40.7302"), new BigDecimal("-74.0003"), "Café Wha?, Greenwich Village, NY, USA",
                    "(212) 555-0111", null,
                    true, daysFromNow(30));
        }

        // Tony — Offering old Stark tech prototypes
        if (tonyAccount != null) {
            created += create(tonyAccount.getId(),
                    "offering-stark-prototypes-ts01",
                    "Offering: Retired Stark Industries prototypes (free to good labs)",
                    "Clearing out the workshop. Giving away decommissioned prototypes, circuit boards, and old arc reactor components. "
                            + "Nothing dangerous, probably. Perfect for engineering students, maker spaces, or anyone who likes tinkering. "
                            + "Pickup only at Stark Tower lobby. First come, first served.",
                    AnnouncementType.OFFERING,
                    USA, US_NY, new BigDecimal("40.7527"), new BigDecimal("-73.9772"), "Stark Tower, Midtown Manhattan, NY, USA",
                    null, "tony@starkindustries.com",
                    true, daysFromNow(14));
        }

        // Fred — Offering free mystery investigation workshops
        if (fredAccount != null) {
            created += create(fredAccount.getId(),
                    "offering-mystery-workshop-fred01",
                    "Offering: Free mystery investigation workshop",
                    "Ever wanted to solve a mystery? I'm hosting a free workshop on basic investigation techniques: "
                            + "evidence gathering, pattern analysis, and trap-building for catching villains in costumes. "
                            + "Open to all ages. Bring a flashlight and a curious mind. Next session: Saturday at Crystal Cove Beach.",
                    AnnouncementType.OFFERING,
                    USA, US_CA, new BigDecimal("33.5950"), new BigDecimal("-117.8311"), "Crystal Cove Beach, CA, USA",
                    "(949) 555-0101", null,
                    true, daysFromNow(21));
        }

        // ── LOST_AND_FOUND ──────────────────────────────────────────────────

        // Peter — Lost camera at Central Park
        if (peterAccount != null) {
            created += create(peterAccount.getId(),
                    "lost-camera-centralpark-pp01",
                    "LOST: Canon camera near Central Park Bow Bridge",
                    "Lost my Canon EOS R6 camera with a 50mm lens near the Bow Bridge in Central Park yesterday around 3pm. "
                            + "It has a small Spider-Man sticker on the strap (don't ask). Huge sentimental value — "
                            + "it has irreplaceable photos on the SD card. Reward offered, no questions asked!",
                    AnnouncementType.LOST_AND_FOUND,
                    USA, US_NY, new BigDecimal("40.7736"), new BigDecimal("-73.9712"), "Bow Bridge, Central Park, NY, USA",
                    null, "peter@dailybugle.com",
                    true, daysFromNow(15));
        }

        // Steve — Found vintage shield replica
        if (steveAccount != null) {
            created += create(steveAccount.getId(),
                    "found-vintage-watch-sr01",
                    "FOUND: Vintage pocket watch in Brooklyn Heights",
                    "Found a beautiful vintage pocket watch on the Brooklyn Heights Promenade near Montague Street. "
                            + "Gold case, engraved initials on the back. Looks like it could be from the 1940s. "
                            + "If you lost this or know who it belongs to, please contact me with a description to claim.",
                    AnnouncementType.LOST_AND_FOUND,
                    USA, US_NY, new BigDecimal("40.6960"), new BigDecimal("-73.9969"), "Brooklyn Heights Promenade, NY, USA",
                    null, "steve@avengers.org",
                    true, daysFromNow(30));
        }

        // ── NEIGHBORHOOD ───────────────────────────────────────────────────────

        // Uri — Neighborhood: startup meetup
        if (uriAccount != null) {
            created += create(uriAccount.getId(),
                    "meetup-startups-nyc-uri01",
                    "NYC Startup Founders Meetup — March 2026",
                    "Organizing an informal meetup for startup founders in NYC. We'll share war stories, pitch ideas, "
                            + "and discuss how to fall in love with the problem, not the solution. "
                            + "Open to all stages: pre-seed to Series C. Light food and coffee provided. "
                            + "RSVP by replying here or dropping an email.",
                    AnnouncementType.NEIGHBORHOOD,
                    USA, US_NY, new BigDecimal("40.7128"), new BigDecimal("-74.0060"), "WeWork, Downtown Manhattan, NY, USA",
                    null, "uri@levine.vc",
                    true, daysFromNow(20));
        }

        // Velma — Neighborhood: book club
        if (velmaAccount != null) {
            created += create(velmaAccount.getId(),
                    "mystery-book-club-velma02",
                    "Mystery Book Club — new members welcome!",
                    "Starting a monthly mystery & detective fiction book club in Crystal Cove. "
                            + "March pick: 'And Then There Were None' by Agatha Christie. "
                            + "We meet the last Sunday of each month at the Crystal Cove Library, 2pm. "
                            + "All ages welcome. Bring your magnifying glass and your theories!",
                    AnnouncementType.NEIGHBORHOOD,
                    USA, US_CA, new BigDecimal("33.5950"), new BigDecimal("-117.8311"), "Crystal Cove Library, CA, USA",
                    null, "velma@mysterymachine.com",
                    true, daysFromNow(90));
        }

        // John Doe — Neighborhood: neighborhood cleanup
        if (johndoeAccount != null) {
            created += create(johndoeAccount.getId(),
                    "park-cleanup-villalobos-jd02",
                    "Neighborhood cleanup at Flushing Meadows–Corona Park",
                    "Organizing a volunteer cleanup at Flushing Meadows–Corona Park, Queens. "
                            + "Saturday, March 15, from 8am to 12pm. Let's take care of our park together! "
                            + "Gloves and trash bags will be provided. Bring water and sunscreen. "
                            + "Meeting point: main entrance near the Unisphere.",
                    AnnouncementType.NEIGHBORHOOD,
                    USA, US_NY, new BigDecimal("40.7498"), new BigDecimal("-73.8448"), "Flushing Meadows–Corona Park, Queens, NY, USA",
                    "(718) 555-0001", null,
                    true, daysFromNow(10));
        }

        if (created > 0) {
            logger.info("Created {} new test announcement(s)", created);
        } else {
            logger.info("All test announcements already exist");
        }
    }

    private int create(UUID ownerAccountId,
                       String slug, String title, String description,
                       AnnouncementType type,
                       String countryCode, String regionCode,
                       BigDecimal lat, BigDecimal lng, String formattedAddress,
                       String contactPhone, String contactEmail,
                       boolean showAuthor, Instant expiresAt) {
        if (announcementRepository.findBySlug(slug).isPresent()) return 0;

        var personOpt = personRepository.findByAccountId(ownerAccountId);
        if (personOpt.isEmpty()) return 0;
        Alias ownerAlias = personOpt.get().getAlias();
        String ownerAliasName = personOpt.get().getAliasName();

        Address address = createAddress(countryCode, regionCode, lat, lng, formattedAddress);
        ContactInfo contactInfo = new ContactInfo(
                contactPhone != null ? List.of(contactPhone) : List.of(),
                contactEmail != null ? List.of(contactEmail) : List.of());

        Announcement announcement = new Announcement(
                null,                       // id
                slug,                       // slug
                ownerAccountId,             // ownerAccountId
                ownerAlias,                 // ownerAlias
                title,                      // title
                description,                // description
                type,                       // announcementType
                AnnouncementStatus.ACTIVE,  // status
                null,                       // place
                address,                    // address
                contactInfo,                // contactInfo
                showAuthor,                 // showAuthor
                true,                       // listedOnProfile
                null,                       // photoUrls
                expiresAt,                  // expiresAt
                null,                       // createdAt (defaults to now)
                null,                       // updatedAt (defaults to createdAt)
                0L,                         // viewCount
                null,                       // neededFrom
                null                        // neededUntil
        );

        Announcement saved = announcementRepository.save(announcement);
        java.util.List<String> photoUrls = DevSeedFileHelper.moveAliasFilesToId("announcements", slug, saved.getId(), "photos");
        if (!photoUrls.isEmpty()) {
            saved.setPhotoUrls(photoUrls);
            announcementRepository.save(saved);
        }
        logger.info("Created test announcement: '{}' (@{}) [{}] with {} photo(s)", title, ownerAliasName, type, photoUrls.size());
        return 1;
    }

    private Instant daysFromNow(int days) {
        return Instant.now().plus(days, ChronoUnit.DAYS);
    }

    private Address createAddress(String countryCode, String regionCode,
                                  BigDecimal lat, BigDecimal lng, String formatted) {
        try {
            CountryEntity country = em.find(CountryEntity.class, countryCode);
            if (country == null) {
                logger.warn("Country '{}' not found — announcement will have no address", countryCode);
                return null;
            }
            RegionEntity region = regionCode != null ? em.find(RegionEntity.class, regionCode) : null;

            AddressEntity addr = new AddressEntity();
            addr.setCountryEntity(country);
            addr.setRegionEntity(region);
            addr.setLatitude(lat);
            addr.setLongitude(lng);
            addr.setFormattedAddress(formatted);
            em.persist(addr);
            em.flush();

            return Address.builder()
                    .id(addr.getId())
                    .latitude(lat)
                    .longitude(lng)
                    .formattedAddress(formatted)
                    .build();
        } catch (Exception e) {
            logger.warn("Could not create address for announcement: {}", e.getMessage());
            return null;
        }
    }
}
