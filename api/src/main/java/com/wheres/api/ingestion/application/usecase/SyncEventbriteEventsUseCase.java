package com.wheres.api.ingestion.application.usecase;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.application.usecase.CheckAliasAvailabilityUseCase;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.alias.domain.service.AliasGenerator;
import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.event.EventSavedEvent;
import com.wheres.api.event.domain.model.EventStatus;
import com.wheres.api.event.domain.model.EventType;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.ingestion.application.dto.EventbriteEventDTO;
import com.wheres.api.ingestion.application.gateway.EventbriteGateway;
import com.wheres.api.ingestion.application.mapper.EventbriteToEventMapper;
import com.wheres.api.ingestion.domain.entity.IngestedRecord;
import com.wheres.api.ingestion.domain.model.DataSource;
import com.wheres.api.ingestion.domain.model.IngestionStatus;
import com.wheres.api.ingestion.domain.repository.IngestedRecordRepository;
import com.wheres.api.shared.feature.domain.entity.Profile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HexFormat;

@Service
public class SyncEventbriteEventsUseCase {

    private static final Logger logger = LoggerFactory.getLogger(SyncEventbriteEventsUseCase.class);
    private static final String CHARLOTTE_EMAIL = "charlotte@wheres.app";
    private static final double DEFAULT_CONFIDENCE = 0.90;

    private final EventbriteGateway eventbriteGateway;
    private final EventbriteToEventMapper mapper;
    private final EventRepository eventRepository;
    private final IngestedRecordRepository ingestedRecordRepository;
    private final AccountRepository accountRepository;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;
    private final CheckAliasAvailabilityUseCase checkAliasAvailabilityUseCase;
    private final AliasGenerator aliasGenerator;
    private final ApplicationEventPublisher eventPublisher;

    public SyncEventbriteEventsUseCase(
            EventbriteGateway eventbriteGateway,
            EventbriteToEventMapper mapper,
            EventRepository eventRepository,
            IngestedRecordRepository ingestedRecordRepository,
            AccountRepository accountRepository,
            FindOrCreateAddressUseCase findOrCreateAddressUseCase,
            CheckAliasAvailabilityUseCase checkAliasAvailabilityUseCase,
            AliasGenerator aliasGenerator,
            ApplicationEventPublisher eventPublisher
    ) {
        this.eventbriteGateway = eventbriteGateway;
        this.mapper = mapper;
        this.eventRepository = eventRepository;
        this.ingestedRecordRepository = ingestedRecordRepository;
        this.accountRepository = accountRepository;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
        this.checkAliasAvailabilityUseCase = checkAliasAvailabilityUseCase;
        this.aliasGenerator = aliasGenerator;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public SyncResult execute(double latitude, double longitude, String within, int pageSize, int maxPages) {
        logger.info("Starting Eventbrite sync near [{}, {}], within {}", latitude, longitude, within);

        Account charlotteAccount = accountRepository.findByUsername(CHARLOTTE_EMAIL)
                .orElseThrow(() -> new IllegalStateException("System account 'charlotte' not found."));

        int imported = 0;
        int skipped = 0;
        int failed = 0;

        for (int page = 1; page <= maxPages; page++) {
            var events = eventbriteGateway.findUpcomingEvents(latitude, longitude, within, page, pageSize);
            if (events.isEmpty()) {
                break;
            }

            for (EventbriteEventDTO dto : events) {
                try {
                    if (importSingleEvent(dto, charlotteAccount)) {
                        imported++;
                    } else {
                        skipped++;
                    }
                } catch (Exception e) {
                    failed++;
                    logger.debug("Failed to sync Eventbrite event {}: {}", dto.id(), e.getMessage());
                }
            }
        }

        logger.info("Eventbrite sync complete: {} imported, {} skipped, {} failed", imported, skipped, failed);
        return new SyncResult(imported, skipped, failed);
    }

    private boolean importSingleEvent(EventbriteEventDTO dto, Account ownerAccount) {
        if (dto == null || dto.id() == null || dto.id().isBlank()) {
            return false;
        }
        if (ingestedRecordRepository.existsBySourceAndExternalId(DataSource.EVENTBRITE, dto.id())) {
            return false;
        }

        String title = mapper.mapTitle(dto);
        if (title == null || title.isBlank()) {
            return false;
        }

        LocalDateTime startDate = mapper.mapStartDate(dto);
        if (startDate == null) {
            return false;
        }

        String aliasName;
        do {
            aliasName = aliasGenerator.generateFromName(title, "event");
        } while (!checkAliasAvailabilityUseCase.execute(aliasName));

        Alias alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.EVENT)
                .build();

        Profile profile = Profile.builder()
                .name(title)
                .description(mapper.mapDescription(dto))
                .build();

        EventType eventType = Boolean.TRUE.equals(dto.onlineEvent()) ? EventType.ONLINE : EventType.PRESENTIAL;
        Address address = resolveAddress(dto);

        Event event = Event.builder()
                .profile(profile)
                .alias(alias)
                .ownerAlias(ownerAccount.getPerson() != null ? ownerAccount.getPerson().getAlias() : null)
                .ownerAccountId(ownerAccount.getId())
                .startDate(startDate)
                .endDate(mapper.mapEndDate(dto))
                .eventType(eventType)
                .status(EventStatus.PUBLISHED)
                .externalUrl(dto.url())
                .address(address)
                .build();

        Event saved = eventRepository.save(event);
        eventPublisher.publishEvent(new EventSavedEvent(saved));

        IngestedRecord record = IngestedRecord.builder()
                .source(DataSource.EVENTBRITE)
                .externalId(dto.id())
                .entityType("EVENT")
                .entityId(saved.getId())
                .status(IngestionStatus.INDEXED)
                .confidenceScore(DEFAULT_CONFIDENCE)
                .ingestedAt(Instant.now())
                .rawDataHash(hashRawData(dto))
                .build();
        ingestedRecordRepository.save(record);

        return true;
    }

    private Address resolveAddress(EventbriteEventDTO dto) {
        if (dto.venue() == null || dto.venue().address() == null) {
            return null;
        }

        Double latitude = dto.venue().latitude();
        Double longitude = dto.venue().longitude();
        if (latitude == null || longitude == null) {
            return null;
        }

        String countryCode = toAlpha3(dto.venue().address().country());
        if (countryCode == null) {
            return null;
        }

        String formattedAddress = dto.venue().address().localizedAddressDisplay();
        if (formattedAddress == null || formattedAddress.isBlank()) {
            formattedAddress = (dto.venue().name() != null ? dto.venue().name() + ", " : "")
                    + dto.venue().address().city();
        }

        NewAddressDTO addressDTO = new NewAddressDTO(
                countryCode,
                BigDecimal.valueOf(latitude),
                BigDecimal.valueOf(longitude),
                dto.venue().address().region(),
                dto.venue().address().postalCode(),
                null,
                dto.venue().address().city(),
                null,
                null,
                dto.venue().address().address1(),
                formattedAddress,
                formattedAddress,
                null,
                null
        );

        return findOrCreateAddressUseCase.execute(addressDTO);
    }

    private String toAlpha3(String alpha2) {
        if (alpha2 == null) {
            return null;
        }
        return switch (alpha2.toUpperCase()) {
            case "BR" -> "BRA";
            case "US" -> "USA";
            case "PT" -> "PRT";
            case "AR" -> "ARG";
            case "CL" -> "CHL";
            case "CO" -> "COL";
            case "MX" -> "MEX";
            case "PE" -> "PER";
            case "UY" -> "URY";
            case "GB" -> "GBR";
            case "FR" -> "FRA";
            case "DE" -> "DEU";
            case "ES" -> "ESP";
            case "IT" -> "ITA";
            case "JP" -> "JPN";
            case "CN" -> "CHN";
            case "IN" -> "IND";
            case "AU" -> "AUS";
            case "CA" -> "CAN";
            default -> null;
        };
    }

    private String hashRawData(EventbriteEventDTO dto) {
        try {
            String content = dto.id() + "|"
                    + (dto.name() != null ? dto.name().text() : "") + "|"
                    + (dto.start() != null ? dto.start().utc() : "") + "|"
                    + dto.url();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            return null;
        }
    }

    public record SyncResult(int imported, int skipped, int failed) {}
}
