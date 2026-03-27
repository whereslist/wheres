package com.wheres.api.service.infrastructure.presenter;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.feed.application.resolver.AliasPhotoResolver;
import com.wheres.api.review.infrastructure.presenter.ReviewPresenter;
import com.wheres.api.service.application.dto.ServiceResponseDTO;
import com.wheres.api.shared.feature.application.dto.ContactInfoDTO;
import com.wheres.api.service.application.dto.ServiceSummaryDTO;
import com.wheres.api.service.domain.entity.AvailabilityDay;
import com.wheres.api.service.domain.entity.AvailabilityShift;
import com.wheres.api.service.domain.entity.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import com.wheres.api.shared.feature.application.dto.PriceDTO;
import com.wheres.api.upload.domain.gateway.StorageGateway;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Currency;
import java.util.List;

@Component
public class ServicePresenter {

    private final StorageGateway storageGateway;
    private final ReviewPresenter reviewPresenter;
    private final AliasPhotoResolver aliasPhotoResolver;

    public ServicePresenter(StorageGateway storageGateway, ReviewPresenter reviewPresenter, AliasPhotoResolver aliasPhotoResolver) {
        this.storageGateway = storageGateway;
        this.reviewPresenter = reviewPresenter;
        this.aliasPhotoResolver = aliasPhotoResolver;
    }

    public ServiceResponseDTO toResponseDTO(Service service) {
        LocalDate createdAt = service.getCreatedAt() != null
                ? service.getCreatedAt().atZone(ZoneId.of("America/Sao_Paulo")).toLocalDate()
                : null;

        List<String> photoUrls = service.getPhotoUrls() == null ? List.of() :
                service.getPhotoUrls().stream()
                        .map(this::generateSecurePhotoUrl)
                        .toList();

        PriceDTO price = service.getPrice() != null
                ? new PriceDTO(service.getPrice(), toCurrency(service.getCurrency()))
                : null;

        var locale = LocaleContextHolder.getLocale();
        java.util.UUID categoryId = service.getCategory() != null ? service.getCategory().getId() : null;
        String categoryName = service.getCategory() != null ? service.getCategory().getName(locale) : null;

        String ownerPhotoUrl = resolveOwnerPhotoUrl(service);

        return new ServiceResponseDTO(
                service.getSlug(),
                service.getOwnerAliasName(),
                service.getOwnerAliasType(),
                ownerPhotoUrl,
                service.isShowProvider(),
                service.getTitle(),
                service.getDescription(),
                service.getAdditionalInfo(),
                price,
                service.getPriceUnit(),
                service.getStatus(),
                service.getMode() != null ? service.getMode().name() : null,
                categoryId,
                categoryName,
                service.getPlaceAliasName(),
                service.getPlaceName(),
                service.getAddressFormatted(),
                buildAddressResponseDTO(service),
                new ContactInfoDTO(
                        service.getContactInfo() != null ? service.getContactInfo().getPhones() : java.util.List.of(),
                        service.getContactInfo() != null ? service.getContactInfo().getEmails() : java.util.List.of()),
                photoUrls,
                createdAt,
                service.getUpdatedAt(),
                service.getSessionDurationMinutes(),
                service.isNegotiable(),
                service.getAvailabilityNote(),
                toAvailableSlotsDTO(service),
                reviewPresenter.toReviewSummaryDTO(service.getReviewSummary())
        );
    }

    public Page<ServiceResponseDTO> toResponsePage(Page<Service> page) {
        return page.map(this::toResponseDTO);
    }

    public ServiceSummaryDTO toSummaryDTO(Service service) {
        String photoUrl = null;
        if (service.getPhotoUrls() != null && !service.getPhotoUrls().isEmpty()) {
            photoUrl = generateSecurePhotoUrl(service.getPhotoUrls().get(0));
        }

        PriceDTO price = service.getPrice() != null
                ? new PriceDTO(service.getPrice(), toCurrency(service.getCurrency()))
                : null;

        Double reviewScore = service.getReviewSummary() != null ? service.getReviewSummary().getScore() : null;
        Integer reviewCount = service.getReviewSummary() != null ? service.getReviewSummary().getReviewsQuantity() : null;

        return new ServiceSummaryDTO(
                service.getSlug(),
                service.getTitle(),
                photoUrl,
                price,
                service.getPriceUnit(),
                service.getMode() != null ? service.getMode().name() : null,
                service.getStatus(),
                service.getAddressFormatted(),
                service.getAvailabilityNote(),
                toAvailableSlotsDTO(service),
                reviewScore,
                reviewCount
        );
    }

    public Page<ServiceSummaryDTO> toSummaryPage(Page<Service> page) {
        return page.map(this::toSummaryDTO);
    }

    private AddressResponseDTO buildAddressResponseDTO(Service service) {
        Address address = service.getAddress();
        if (address == null && service.getPlace() != null) {
            address = service.getPlace().getAddress();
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

    private Currency toCurrency(String code) {
        try {
            return Currency.getInstance(code != null ? code : "USD");
        } catch (IllegalArgumentException e) {
            return Currency.getInstance("USD");
        }
    }

    private Map<String, List<String>> toAvailableSlotsDTO(Service service) {
        Map<AvailabilityDay, List<AvailabilityShift>> slots = service.getAvailableSlots();
        Map<String, List<String>> result = new LinkedHashMap<>();
        for (Map.Entry<AvailabilityDay, List<AvailabilityShift>> entry : slots.entrySet()) {
            result.put(entry.getKey().name(),
                    entry.getValue().stream().map(AvailabilityShift::name).toList());
        }
        return result;
    }

    private String resolveOwnerPhotoUrl(Service service) {
        return aliasPhotoResolver.resolve(service.getOwnerAliasName(), service.getOwnerAliasType())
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
