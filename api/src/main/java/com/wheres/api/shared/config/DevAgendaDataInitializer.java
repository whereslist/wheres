package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.agenda.domain.entity.AgendaItem;
import com.wheres.api.agenda.domain.model.AgendaItemType;
import com.wheres.api.agenda.domain.repository.AgendaItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
@Profile("dev")
@Order(5)
public class DevAgendaDataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevAgendaDataInitializer.class);

    private final AccountRepository accountRepository;
    private final AgendaItemRepository agendaItemRepository;

    public DevAgendaDataInitializer(
            AccountRepository accountRepository,
            AgendaItemRepository agendaItemRepository) {
        this.accountRepository = accountRepository;
        this.agendaItemRepository = agendaItemRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Checking dev agenda items...");

        LocalDate today = LocalDate.now();
        int created = 0;

        // ── Uri Levine — investor / tech entrepreneur ──────────────────────────
        Account uri = accountRepository.findByUsername("uri@levine.vc").orElse(null);
        if (uri != null && agendaItemRepository.findByAccountId(uri.getId()).isEmpty()) {

            // TechStart Hub keynote (matches his Startup Week event on Day +15)
            created += save(AgendaItem.builder()
                    .accountId(uri.getId())
                    .type(AgendaItemType.PLATFORM_PLACE)
                    .linkedPlaceAliasName("techstarthubnyc")
                    .scheduledDate(today.plusDays(15))
                    .scheduledStartTime(LocalTime.of(10, 0))
                    .notes("Keynote: Fall in Love with the Problem — Startup Week Day 1")
                    .build());

            // Garage VC deep-dive session (matches his Startup Week event on Day +16)
            created += save(AgendaItem.builder()
                    .accountId(uri.getId())
                    .type(AgendaItemType.PLATFORM_PLACE)
                    .linkedPlaceAliasName("garagevcnyc")
                    .scheduledDate(today.plusDays(16))
                    .scheduledStartTime(LocalTime.of(14, 0))
                    .notes("Lessons from Building Waze — intimate session for portfolio founders")
                    .build());

            // External: YC Demo Day
            created += save(AgendaItem.builder()
                    .accountId(uri.getId())
                    .type(AgendaItemType.EXTERNAL)
                    .title("YC Demo Day — W2025")
                    .scheduledDate(today.plusDays(30))
                    .scheduledStartTime(LocalTime.of(9, 0))
                    .locationName("Y Combinator, Mountain View, CA")
                    .notes("Evaluate winter batch startups")
                    .build());

            // External: Book talk
            created += save(AgendaItem.builder()
                    .accountId(uri.getId())
                    .type(AgendaItemType.EXTERNAL)
                    .title("Book Talk: Fall in Love with the Problem")
                    .scheduledDate(today.plusDays(22))
                    .scheduledStartTime(LocalTime.of(18, 30))
                    .locationName("Barnes & Noble, 97 Warren St, New York")
                    .build());

            logger.info("Seeded agenda for Uri Levine (4 items)");
        }

        // ── Bob Dylan — folk musician ──────────────────────────────────────────
        Account dylan = accountRepository.findByUsername("bobdylan@greenwich.com").orElse(null);
        if (dylan != null && agendaItemRepository.findByAccountId(dylan.getId()).isEmpty()) {

            // PAST: Cafe Wha? open mic — 2 months ago
            created += save(AgendaItem.builder()
                    .accountId(dylan.getId())
                    .type(AgendaItemType.PLATFORM_PLACE)
                    .linkedPlaceAliasName("cafewha")
                    .scheduledDate(today.minusDays(60))
                    .scheduledStartTime(LocalTime.of(21, 0))
                    .notes("First open mic at Cafe Wha — debut in Greenwich Village")
                    .build());

            // PAST: Recording session — 3 weeks ago
            created += save(AgendaItem.builder()
                    .accountId(dylan.getId())
                    .type(AgendaItemType.EXTERNAL)
                    .title("Recording Session — Columbia Studios")
                    .scheduledDate(today.minusDays(21))
                    .scheduledStartTime(LocalTime.of(10, 0))
                    .locationName("Columbia Recording Studios, 799 7th Ave, New York")
                    .notes("Tracking album cuts — session B")
                    .build());

            // PAST: The Bitter End support act — 10 days ago
            created += save(AgendaItem.builder()
                    .accountId(dylan.getId())
                    .type(AgendaItemType.PLATFORM_PLACE)
                    .linkedPlaceAliasName("bitterend")
                    .scheduledDate(today.minusDays(10))
                    .scheduledStartTime(LocalTime.of(20, 0))
                    .notes("Opening for Pete Seeger — 45 min support set")
                    .build());

            // UPCOMING: Village Vanguard — duet with Joan Baez (matches Folk Revival event on Day +12)
            created += save(AgendaItem.builder()
                    .accountId(dylan.getId())
                    .type(AgendaItemType.PLATFORM_PLACE)
                    .linkedPlaceAliasName("villagevanguard")
                    .scheduledDate(today.plusDays(12))
                    .scheduledStartTime(LocalTime.of(20, 30))
                    .notes("Surprise duet with Joan Baez — second set")
                    .build());

            // UPCOMING: External: Newport Folk Festival
            created += save(AgendaItem.builder()
                    .accountId(dylan.getId())
                    .type(AgendaItemType.EXTERNAL)
                    .title("Newport Folk Festival")
                    .scheduledDate(today.plusDays(45))
                    .locationName("Fort Adams State Park, Newport, RI")
                    .build());

            logger.info("Seeded agenda for Bob Dylan (5 items — 3 past, 2 upcoming)");
        }

        // ── Joan Baez — folk singer and activist ──────────────────────────────
        Account baez = accountRepository.findByUsername("joanbaez@greenwich.com").orElse(null);
        if (baez != null && agendaItemRepository.findByAccountId(baez.getId()).isEmpty()) {

            // Village Vanguard concert (matches Folk Revival event on Day +12)
            created += save(AgendaItem.builder()
                    .accountId(baez.getId())
                    .type(AgendaItemType.PLATFORM_PLACE)
                    .linkedPlaceAliasName("villagevanguard")
                    .scheduledDate(today.plusDays(12))
                    .scheduledStartTime(LocalTime.of(20, 30))
                    .notes("Two full sets — folk ballads and protest songs")
                    .build());

            // External: Civil rights march
            created += save(AgendaItem.builder()
                    .accountId(baez.getId())
                    .type(AgendaItemType.EXTERNAL)
                    .title("Civil Rights March on Washington")
                    .scheduledDate(today.plusDays(60))
                    .locationName("National Mall, Washington, D.C.")
                    .notes("Singing at the march")
                    .build());

            logger.info("Seeded agenda for Joan Baez (2 items)");
        }

        // ── Allen Ginsberg — Beat poet ─────────────────────────────────────────
        Account ginsberg = accountRepository.findByUsername("allenginsberg@greenwich.com").orElse(null);
        if (ginsberg != null && agendaItemRepository.findByAccountId(ginsberg.getId()).isEmpty()) {

            // The Bitter End — Howl reading (matches event on Day +9)
            created += save(AgendaItem.builder()
                    .accountId(ginsberg.getId())
                    .type(AgendaItemType.PLATFORM_PLACE)
                    .linkedPlaceAliasName("bitterend")
                    .scheduledDate(today.plusDays(9))
                    .scheduledStartTime(LocalTime.of(20, 0))
                    .notes("Reading Howl Parts I & II alongside Jack Kerouac")
                    .build());

            // External: Anti-war poetry reading
            created += save(AgendaItem.builder()
                    .accountId(ginsberg.getId())
                    .type(AgendaItemType.EXTERNAL)
                    .title("Anti-War Poetry Reading")
                    .scheduledDate(today.plusDays(20))
                    .scheduledStartTime(LocalTime.of(17, 0))
                    .locationName("Central Park, New York")
                    .notes("Poetry as protest — collective open-air readings")
                    .build());

            logger.info("Seeded agenda for Allen Ginsberg (2 items)");
        }

        // ── Dave Van Ronk — folk guitarist and mentor ─────────────────────────
        Account vanRonk = accountRepository.findByUsername("davevanronk@greenwich.com").orElse(null);
        if (vanRonk != null && agendaItemRepository.findByAccountId(vanRonk.getId()).isEmpty()) {

            // Cafe Wha? open stage (matches Folk Revival event on Day +8)
            created += save(AgendaItem.builder()
                    .accountId(vanRonk.getId())
                    .type(AgendaItemType.PLATFORM_PLACE)
                    .linkedPlaceAliasName("cafewha")
                    .scheduledDate(today.plusDays(8))
                    .scheduledStartTime(LocalTime.of(21, 0))
                    .notes("Open stage — informal mentoring for local musicians")
                    .build());

            // External: Guitar workshop
            created += save(AgendaItem.builder()
                    .accountId(vanRonk.getId())
                    .type(AgendaItemType.EXTERNAL)
                    .title("Fingerpicking Guitar Workshop")
                    .scheduledDate(today.plusDays(14))
                    .scheduledStartTime(LocalTime.of(15, 0))
                    .locationName("Folklore Center, 110 MacDougal St, New York")
                    .notes("Fingerpicking workshop for beginners and intermediate players")
                    .build());

            logger.info("Seeded agenda for Dave Van Ronk (2 items)");
        }

        // ── Jack Kerouac — Beat novelist ──────────────────────────────────────
        Account kerouac = accountRepository.findByUsername("jackkerouac@greenwich.com").orElse(null);
        if (kerouac != null && agendaItemRepository.findByAccountId(kerouac.getId()).isEmpty()) {

            // Cafe Wha? reading (matches Beat Literary Circle event on Day +7)
            created += save(AgendaItem.builder()
                    .accountId(kerouac.getId())
                    .type(AgendaItemType.PLATFORM_PLACE)
                    .linkedPlaceAliasName("cafewha")
                    .scheduledDate(today.plusDays(7))
                    .scheduledStartTime(LocalTime.of(19, 0))
                    .notes("On The Road reading to live jazz accompaniment")
                    .build());

            // External: Cross-country road trip
            created += save(AgendaItem.builder()
                    .accountId(kerouac.getId())
                    .type(AgendaItemType.EXTERNAL)
                    .title("Cross-Country Road Trip — NYC to San Francisco")
                    .scheduledDate(today.plusDays(35))
                    .locationName("Starting: Greenwich Village, New York")
                    .notes("Research for the next book — like On The Road, but the sequel")
                    .build());

            logger.info("Seeded agenda for Jack Kerouac (2 items)");
        }

        if (created > 0) {
            logger.info("Created {} new dev agenda item(s)", created);
        } else {
            logger.info("All dev agenda items already exist");
        }
    }

    private int save(AgendaItem item) {
        agendaItemRepository.save(item);
        return 1;
    }
}
