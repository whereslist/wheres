package com.wheres.api.ingestion.application.usecase;

import com.wheres.api.address.application.dto.NewAddressDTO;
import com.wheres.api.address.application.usecase.FindOrCreateAddressUseCase;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.application.usecase.CheckAliasAvailabilityUseCase;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.alias.domain.service.AliasGenerator;
import com.wheres.api.category.domain.entity.Category;
import com.wheres.api.category.domain.repository.CategoryRepository;
import com.wheres.api.ingestion.application.dto.OverturePoiDTO;
import com.wheres.api.ingestion.application.mapper.OvertureCategoryMapping;
import com.wheres.api.ingestion.domain.entity.IngestedRecord;
import com.wheres.api.ingestion.domain.model.DataSource;
import com.wheres.api.ingestion.domain.model.IngestionStatus;
import com.wheres.api.ingestion.domain.repository.IngestedRecordRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.event.PlaceSavedEvent;
import com.wheres.api.place.domain.model.PlaceFilter;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.placeOwner.domain.entity.PlaceOwner;
import com.wheres.api.shared.feature.domain.entity.ContactInfo;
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
import java.util.HexFormat;
import java.util.List;

@Service
public class ImportSinglePoiUseCase {

    private static final Logger logger = LoggerFactory.getLogger(ImportSinglePoiUseCase.class);
    private static final double DEFAULT_CONFIDENCE = 0.85;

    private final IngestedRecordRepository ingestedRecordRepository;
    private final PlaceRepository placeRepository;
    private final CategoryRepository categoryRepository;
    private final FindOrCreateAddressUseCase findOrCreateAddressUseCase;
    private final CheckAliasAvailabilityUseCase checkAliasAvailabilityUseCase;
    private final AliasGenerator aliasGenerator;
    private final ApplicationEventPublisher eventPublisher;

    public ImportSinglePoiUseCase(
            IngestedRecordRepository ingestedRecordRepository,
            PlaceRepository placeRepository,
            CategoryRepository categoryRepository,
            FindOrCreateAddressUseCase findOrCreateAddressUseCase,
            CheckAliasAvailabilityUseCase checkAliasAvailabilityUseCase,
            AliasGenerator aliasGenerator,
            ApplicationEventPublisher eventPublisher) {
        this.ingestedRecordRepository = ingestedRecordRepository;
        this.placeRepository = placeRepository;
        this.categoryRepository = categoryRepository;
        this.findOrCreateAddressUseCase = findOrCreateAddressUseCase;
        this.checkAliasAvailabilityUseCase = checkAliasAvailabilityUseCase;
        this.aliasGenerator = aliasGenerator;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public boolean execute(OverturePoiDTO poi, PlaceOwner charlotteOwner) {
        if (ingestedRecordRepository.existsBySourceAndExternalId(DataSource.OVERTURE, poi.id())) {
            return false;
        }

        String categoryName = OvertureCategoryMapping.mapCategory(poi.primaryCategory());
        Category category = resolveCategory(categoryName);
        if (category == null) {
            logger.debug("No matching category for '{}', skipping POI: {}", categoryName, poi.name());
            return false;
        }

        String formattedAddress = buildFormattedAddress(poi);
        String countryCode = convertCountryCode(poi.countryCode());
        if (countryCode == null) {
            logger.debug("Unknown country code '{}', skipping POI: {}", poi.countryCode(), poi.name());
            return false;
        }

        NewAddressDTO addressDTO = new NewAddressDTO(
                countryCode,
                BigDecimal.valueOf(poi.latitude()),
                BigDecimal.valueOf(poi.longitude()),
                null, poi.postcode(), null, poi.locality(),
                null, null, poi.freeform(),
                formattedAddress, formattedAddress, null, null
        );
        Address address = findOrCreateAddressUseCase.execute(addressDTO);

        String aliasName;
        do {
            aliasName = aliasGenerator.generateFromName(poi.name(), "place");
        } while (!checkAliasAvailabilityUseCase.execute(aliasName));

        Alias alias = Alias.builder()
                .aliasName(aliasName)
                .aliasType(AliasType.PLACE)
                .build();

        Profile profile = Profile.builder()
                .name(truncate(poi.name(), 60))
                .build();

        PlaceFilter placeFilter = OvertureCategoryMapping.inferPlaceFilter(poi.primaryCategory());

        ContactInfo contactInfo = new ContactInfo();
        if (poi.phones() != null) contactInfo.setPhones(poi.phones());
        if (poi.emails() != null) contactInfo.setEmails(poi.emails());

        Place place = Place.builder()
                .profile(profile)
                .alias(alias)
                .category(category)
                .address(address)
                .placeOwner(charlotteOwner)
                .placeFilter(placeFilter)
                .contactInfo(contactInfo)
                .dataSource(DataSource.OVERTURE)
                .websiteUrl(poi.websiteUrl())
                .build();

        Place savedPlace = placeRepository.save(place);
        eventPublisher.publishEvent(new PlaceSavedEvent(savedPlace));

        IngestedRecord record = IngestedRecord.builder()
                .source(DataSource.OVERTURE)
                .externalId(poi.id())
                .entityType("PLACE")
                .entityId(savedPlace.getId())
                .status(IngestionStatus.INDEXED)
                .confidenceScore(DEFAULT_CONFIDENCE)
                .ingestedAt(Instant.now())
                .rawDataHash(hashRawData(poi))
                .build();
        ingestedRecordRepository.save(record);

        return true;
    }

    private Category resolveCategory(String categoryName) {
        List<Category> matches = categoryRepository.searchByName(categoryName);
        if (matches.isEmpty()) {
            matches = categoryRepository.searchByName("Other");
        }
        return matches.isEmpty() ? null : matches.get(0);
    }

    private String buildFormattedAddress(OverturePoiDTO poi) {
        StringBuilder sb = new StringBuilder();
        if (poi.freeform() != null) sb.append(poi.freeform());
        if (poi.locality() != null) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(poi.locality());
        }
        if (poi.region() != null) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(poi.region());
        }
        if (poi.countryCode() != null) {
            if (!sb.isEmpty()) sb.append(", ");
            sb.append(poi.countryCode().toUpperCase());
        }
        return sb.isEmpty() ? poi.name() : sb.toString();
    }

    private String convertCountryCode(String alpha2) {
        if (alpha2 == null) return null;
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

    private String truncate(String value, int maxLength) {
        if (value == null) return null;
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }

    private String hashRawData(OverturePoiDTO poi) {
        try {
            String content = poi.name() + "|" + poi.latitude() + "|" + poi.longitude()
                    + "|" + poi.primaryCategory() + "|" + poi.websiteUrl();
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            return null;
        }
    }
}
