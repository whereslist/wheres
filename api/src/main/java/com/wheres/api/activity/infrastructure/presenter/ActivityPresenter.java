package com.wheres.api.activity.infrastructure.presenter;

import com.wheres.api.activity.application.dto.ActivityResponseDTO;
import com.wheres.api.activity.application.dto.ActivityScheduleDTO;
import com.wheres.api.activity.application.dto.ActivitySummaryDTO;
import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.ZoneId;
import java.util.List;

@Component
public class ActivityPresenter {

    private final StorageGateway storageGateway;
    private final AliasPhotoResolver aliasPhotoResolver;

    public ActivityPresenter(StorageGateway storageGateway, AliasPhotoResolver aliasPhotoResolver) {
        this.storageGateway = storageGateway;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    public ActivityResponseDTO toResponseDTO(Activity activity) {
        List<String> photoUrls = activity.getPhotoUrls() == null ? List.of() :
                activity.getPhotoUrls().stream()
                        .map(this::generateSecurePhotoUrl)
                        .toList();

        List<ActivityScheduleDTO> schedules = activity.getSchedules() == null ? List.of() :
                activity.getSchedules().stream()
                        .map(s -> new ActivityScheduleDTO(
                                s.getDayOfWeek(),
                                s.getStartTime(),
                                s.getEndTime(),
                                s.getRecurrenceType()))
                        .toList();

        ZoneId tz = resolvePlaceTimezone(activity);
        boolean happeningNow = activity.isHappeningNow(tz);

        String categoryName = null;
        if (activity.getCategory() != null && activity.getCategory().getText() != null) {
            categoryName = activity.getCategory().getText().getDefaultText();
        }

        return new ActivityResponseDTO(
                activity.getSlug(),
                activity.getOwnerAliasName(),
                activity.getOwnerAliasType(),
                resolveOwnerPhotoUrl(activity),
                activity.getTitle(),
                activity.getDescription(),
                activity.getPlaceAliasName(),
                activity.getPlaceName(),
                activity.getAddressFormatted(),
                buildAddressResponseDTO(activity),
                categoryName,
                schedules,
                activity.isFree(),
                activity.getPrice(),
                activity.getCurrency(),
                activity.getSkillLevel(),
                activity.getCapacity(),
                activity.getStatus(),
                photoUrls,
                activity.getTags(),
                activity.getParticipantCount(),
                activity.getNextOccurrence(),
                happeningNow,
                activity.getCreatedAt(),
                activity.getUpdatedAt()
        );
    }

    public Page<ActivityResponseDTO> toResponsePage(Page<Activity> page) {
        return page.map(this::toResponseDTO);
    }

    public ActivitySummaryDTO toSummaryDTO(Activity activity) {
        String firstPhotoUrl = null;
        if (activity.getPhotoUrls() != null && !activity.getPhotoUrls().isEmpty()) {
            firstPhotoUrl = generateSecurePhotoUrl(activity.getPhotoUrls().get(0));
        }

        ZoneId tz = resolvePlaceTimezone(activity);
        boolean happeningNow = activity.isHappeningNow(tz);

        List<ActivityScheduleDTO> schedules = activity.getSchedules() == null ? List.of() :
                activity.getSchedules().stream()
                        .map(s -> new ActivityScheduleDTO(
                                s.getDayOfWeek(),
                                s.getStartTime(),
                                s.getEndTime(),
                                s.getRecurrenceType()))
                        .toList();

        return new ActivitySummaryDTO(
                activity.getSlug(),
                activity.getTitle(),
                activity.getOwnerAliasName(),
                activity.getPlaceAliasName(),
                activity.getPlaceName(),
                activity.getAddressFormatted(),
                activity.isFree(),
                activity.getPrice(),
                activity.getCurrency(),
                firstPhotoUrl,
                activity.getParticipantCount(),
                activity.getNextOccurrence(),
                happeningNow,
                schedules
        );
    }

    public Page<ActivitySummaryDTO> toSummaryPage(Page<Activity> page) {
        return page.map(this::toSummaryDTO);
    }

    private AddressResponseDTO buildAddressResponseDTO(Activity activity) {
        Address address = activity.getEffectiveAddress();
        if (address == null) return null;

        AddressResponseDTO.CountryDTO countryDto = null;
        if (address.getCountry() != null) {
            var locale = LocaleContextHolder.getLocale();
            countryDto = new AddressResponseDTO.CountryDTO(
                    address.getCountry().getCountryCode(),
                    address.getCountry().getCountryCodeAlpha2(),
                    address.getCountry().getName(locale));
        }

        AddressResponseDTO.RegionDTO regionDto = null;
        var region = address.getRegion();
        if (region == null && address.getStreet() != null && address.getStreet().getCity() != null) {
            region = address.getStreet().getCity().getRegion();
        }
        if (region != null) {
            var locale = LocaleContextHolder.getLocale();
            regionDto = new AddressResponseDTO.RegionDTO(
                    region.getRegionShortCode(),
                    region.getName(locale));
        }

        return new AddressResponseDTO(
                address.getId(),
                address.getDisplayAddressOrFallback(),
                address.getLatitude(),
                address.getLongitude(),
                address.getNumber(),
                address.getUnitNumber(),
                countryDto,
                regionDto);
    }

    private ZoneId resolvePlaceTimezone(Activity activity) {
        try {
            var addr = activity.getEffectiveAddress();
            if (addr != null && addr.getStreet() != null
                    && addr.getStreet().getCity() != null
                    && addr.getStreet().getCity().getTimeZone() != null) {
                return ZoneId.of(addr.getStreet().getCity().getTimeZone().getTimeZone());
            }
        } catch (Exception ignored) {}
        return ZoneId.of("America/Sao_Paulo");
    }

    private String resolveOwnerPhotoUrl(Activity activity) {
        if (activity.getOwnerAliasName() == null || activity.getOwnerAliasType() == null) return null;
        return aliasPhotoResolver.resolve(activity.getOwnerAliasName(), activity.getOwnerAliasType())
                .map(this::generateSecurePhotoUrl)
                .orElse(null);
    }

    private String generateSecurePhotoUrl(String photoPath) {
        if (photoPath == null) return null;
        if (photoPath.startsWith("http://") || photoPath.startsWith("https://")) {
            return photoPath;
        }
        return storageGateway.generateTemporaryAccessUrl(photoPath, Duration.ofMinutes(5));
    }
}
