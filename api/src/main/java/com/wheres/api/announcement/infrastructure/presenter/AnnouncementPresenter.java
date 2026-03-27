package com.wheres.api.announcement.infrastructure.presenter;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.announcement.application.dto.AnnouncementResponseDTO;
import com.wheres.api.shared.feature.application.dto.ContactInfoDTO;
import com.wheres.api.announcement.application.dto.AnnouncementSummaryDTO;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Component
public class AnnouncementPresenter {

    private final StorageGateway storageGateway;
    private final AliasPhotoResolver aliasPhotoResolver;

    public AnnouncementPresenter(StorageGateway storageGateway, AliasPhotoResolver aliasPhotoResolver) {
        this.storageGateway = storageGateway;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    public AnnouncementResponseDTO toResponseDTO(Announcement announcement) {
        LocalDate createdAt = announcement.getCreatedAt() != null
                ? announcement.getCreatedAt().atZone(ZoneId.of("America/Sao_Paulo")).toLocalDate()
                : null;
        LocalDate updatedAt = announcement.getUpdatedAt() != null
                ? announcement.getUpdatedAt().atZone(ZoneId.of("America/Sao_Paulo")).toLocalDate()
                : null;
        LocalDate expiresAt = announcement.getExpiresAt() != null
                ? announcement.getExpiresAt().atZone(ZoneId.of("America/Sao_Paulo")).toLocalDate()
                : null;

        List<String> photoUrls = announcement.getPhotoUrls() == null ? List.of() :
                announcement.getPhotoUrls().stream()
                        .map(this::generateSecurePhotoUrl)
                        .toList();

        String ownerPhotoUrl = aliasPhotoResolver.resolve(announcement.getOwnerAliasName(), announcement.getOwnerAliasType())
                .map(this::generateSecurePhotoUrl)
                .orElse(null);

        return new AnnouncementResponseDTO(
                announcement.getSlug(),
                announcement.getOwnerAliasName(),
                announcement.getOwnerAliasType(),
                ownerPhotoUrl,
                announcement.isShowAuthor(),
                announcement.getTitle(),
                announcement.getDescription(),
                announcement.getAnnouncementType(),
                announcement.getStatus(),
                announcement.getPlaceAliasName(),
                announcement.getPlaceName(),
                announcement.getAddressFormatted(),
                buildAddressResponseDTO(announcement),
                new ContactInfoDTO(
                        announcement.getContactInfo() != null ? announcement.getContactInfo().getPhones() : java.util.List.of(),
                        announcement.getContactInfo() != null ? announcement.getContactInfo().getEmails() : java.util.List.of()),
                photoUrls,
                expiresAt,
                createdAt,
                updatedAt,
                announcement.getViewCount(),
                announcement.getNeededFrom(),
                announcement.getNeededUntil()
        );
    }

    public Page<AnnouncementResponseDTO> toResponsePage(Page<Announcement> page) {
        return page.map(this::toResponseDTO);
    }

    public AnnouncementSummaryDTO toSummaryDTO(Announcement announcement) {
        LocalDate createdAt = announcement.getCreatedAt() != null
                ? announcement.getCreatedAt().atZone(ZoneId.of("America/Sao_Paulo")).toLocalDate()
                : null;

        String photoUrl = null;
        if (announcement.getPhotoUrls() != null && !announcement.getPhotoUrls().isEmpty()) {
            photoUrl = generateSecurePhotoUrl(announcement.getPhotoUrls().get(0));
        }

        return new AnnouncementSummaryDTO(
                announcement.getSlug(),
                announcement.getTitle(),
                photoUrl,
                announcement.getAnnouncementType(),
                announcement.getStatus(),
                announcement.getAddressFormatted(),
                createdAt,
                announcement.getNeededFrom(),
                announcement.getNeededUntil()
        );
    }

    public Page<AnnouncementSummaryDTO> toSummaryPage(Page<Announcement> page) {
        return page.map(this::toSummaryDTO);
    }

    private AddressResponseDTO buildAddressResponseDTO(Announcement announcement) {
        Address address = announcement.getAddress();
        if (address == null && announcement.getPlace() != null) {
            address = announcement.getPlace().getAddress();
        }
        if (address == null) return null;

        AddressResponseDTO.CountryDTO countryDto = null;
        if (address.getCountry() != null) {
            var locale = LocaleContextHolder.getLocale();
            countryDto = new AddressResponseDTO.CountryDTO(
                    address.getCountry().getCountryCode(),
                    address.getCountry().getCountryCodeAlpha2(),
                    address.getCountry().getName(locale)
            );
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
                    region.getName(locale)
            );
        }

        return new AddressResponseDTO(
                address.getId(),
                address.getDisplayAddressOrFallback(),
                address.getLatitude(),
                address.getLongitude(),
                address.getNumber(),
                address.getUnitNumber(),
                countryDto,
                regionDto
        );
    }

    private String generateSecurePhotoUrl(String photoPath) {
        if (photoPath == null) return null;
        if (photoPath.startsWith("http://") || photoPath.startsWith("https://")) {
            return photoPath;
        }
        return storageGateway.generateTemporaryAccessUrl(photoPath, Duration.ofMinutes(5));
    }
}
