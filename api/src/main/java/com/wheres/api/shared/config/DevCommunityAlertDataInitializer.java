package com.wheres.api.shared.config;

import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.communityAlert.domain.model.AlertCategory;
import com.wheres.api.communityAlert.domain.model.AlertStatus;
import com.wheres.api.communityAlert.domain.model.AlertTtl;
import com.wheres.api.communityAlert.domain.model.CommunityAlertType;
import com.wheres.api.communityAlert.infrastructure.persistence.CommunityAlertEntity;
import com.wheres.api.communityAlert.infrastructure.persistence.SpringDataCommunityAlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Component
@org.springframework.context.annotation.Profile("dev")
@Order(20)
public class DevCommunityAlertDataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DevCommunityAlertDataInitializer.class);

    // Crystal Cove, CA
    private static final BigDecimal CC_LAT = new BigDecimal("33.5669");
    private static final BigDecimal CC_LON = new BigDecimal("-117.8340");

    // Greenwich Village, NYC
    private static final BigDecimal GV_LAT = new BigDecimal("40.7335");
    private static final BigDecimal GV_LON = new BigDecimal("-74.0027");

    private final SpringDataCommunityAlertRepository alertRepository;
    private final AccountRepository accountRepository;

    public DevCommunityAlertDataInitializer(SpringDataCommunityAlertRepository alertRepository,
                                            AccountRepository accountRepository) {
        this.alertRepository = alertRepository;
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (alertRepository.count() > 0) {
            log.info("Community alerts already seeded. Skipping.");
            return;
        }

        UUID fredId = accountRepository.findByUsername("fred@mysterymachine.com")
                .map(a -> a.getId()).orElse(null);
        UUID velmaId = accountRepository.findByUsername("velma@mysterymachine.com")
                .map(a -> a.getId()).orElse(null);
        UUID shaggyId = accountRepository.findByUsername("shaggy@mysterymachine.com")
                .map(a -> a.getId()).orElse(null);

        if (fredId == null) {
            log.warn("Test accounts not found. Skipping community alert seeding.");
            return;
        }

        UUID fallback = fredId;

        // ── Crystal Cove alerts ──
        save(CommunityAlertType.SECURITY_ALERT, AlertCategory.SECURITY,
                "Suspicious person spotted near the museum. Avoid the area for now.",
                CC_LAT, CC_LON, "Crystal Cove Museum", fredId);

        save(CommunityAlertType.LOST_PET, AlertCategory.LOST_AND_FOUND,
                "Missing brown dachshund. Last seen near the beach this morning.",
                CC_LAT.add(new BigDecimal("0.003")), CC_LON.add(new BigDecimal("0.002")),
                "Crystal Cove Beach", shaggyId != null ? shaggyId : fallback);

        save(CommunityAlertType.ROAD_BLOCKED, AlertCategory.URBAN,
                "Fallen tree blocking the road to Creepy Mansion. Use the alternate route.",
                CC_LAT.subtract(new BigDecimal("0.008")), CC_LON.subtract(new BigDecimal("0.004")),
                "Creepy Mansion Road", velmaId != null ? velmaId : fallback);

        save(CommunityAlertType.STRAY_ANIMAL, AlertCategory.LOST_AND_FOUND,
                "Injured stray cat near the beach entrance. Appears to need help.",
                CC_LAT.add(new BigDecimal("0.001")), CC_LON.subtract(new BigDecimal("0.001")),
                "Crystal Cove Beach - entrance", shaggyId != null ? shaggyId : fallback);

        save(CommunityAlertType.HAZARD, AlertCategory.URBAN,
                "Downed power line on the sidewalk. Do not approach.",
                CC_LAT.subtract(new BigDecimal("0.005")), CC_LON.add(new BigDecimal("0.006")),
                "Crystal Cove Square", fredId);

        // ── Greenwich Village alerts ──
        save(CommunityAlertType.POTHOLE, AlertCategory.URBAN,
                "Large pothole on the sidewalk. Hazard for cyclists and pedestrians.",
                GV_LAT, GV_LON,
                "W 4th St & MacDougal St", velmaId != null ? velmaId : fallback);

        save(CommunityAlertType.NOISE_COMPLAINT, AlertCategory.URBAN,
                "Construction noise ongoing since 6am. Woke up the whole block.",
                GV_LAT.add(new BigDecimal("0.002")), GV_LON.add(new BigDecimal("0.001")),
                "W 4th St - Greenwich Village", fredId);

        save(CommunityAlertType.SUSPICIOUS_ACTIVITY, AlertCategory.SECURITY,
                "Someone trying car door handles on parked vehicles.",
                GV_LAT.subtract(new BigDecimal("0.003")), GV_LON.subtract(new BigDecimal("0.002")),
                "MacDougal St - Greenwich Village", shaggyId != null ? shaggyId : fallback);

        log.info("Seeded {} community alerts.", 8);
    }

    private void save(CommunityAlertType type, AlertCategory category,
                      String description, BigDecimal lat, BigDecimal lon,
                      String locationLabel, UUID creatorId) {
        CommunityAlertEntity e = new CommunityAlertEntity();
        e.setCreatorAccountId(creatorId);
        e.setType(type);
        e.setCategory(category);
        e.setDescription(description);
        e.setLatitude(lat);
        e.setLongitude(lon);
        e.setLocationLabel(locationLabel);
        e.setStatus(AlertStatus.ACTIVE);
        e.setConfirmCount(0);
        e.setDismissCount(0);
        e.setCreatedAt(Instant.now().minus((long) (Math.random() * 120), ChronoUnit.MINUTES));
        // Dev TTL: 1 year so alerts never expire during development
        e.setExpiresAt(Instant.now().plus(365, ChronoUnit.DAYS));
        e.setSlug(type.name().toLowerCase().replace('_', '-') + "-" + UUID.randomUUID().toString().substring(0, 6));
        alertRepository.save(e);
    }
}
