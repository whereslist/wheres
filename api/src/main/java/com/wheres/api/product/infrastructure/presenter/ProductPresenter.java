package com.wheres.api.product.infrastructure.presenter;

import com.wheres.api.address.application.dto.AddressResponseDTO;
import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.product.application.dto.ProductResponseDTO;
import com.wheres.api.product.application.dto.ProductSummaryDTO;
import com.wheres.api.product.domain.entity.Product;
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
public class ProductPresenter {

    private final StorageGateway storageGateway;

    public ProductPresenter(StorageGateway storageGateway) {
        this.storageGateway = storageGateway;
    }

    public ProductResponseDTO toResponseDTO(Product product) {
        LocalDate createdAt = product.getCreatedAt() != null
                ? product.getCreatedAt().atZone(ZoneId.of("America/Sao_Paulo")).toLocalDate()
                : null;
        LocalDate updatedAt = product.getUpdatedAt() != null
                ? product.getUpdatedAt().atZone(ZoneId.of("America/Sao_Paulo")).toLocalDate()
                : null;

        List<String> photoUrls = product.getPhotoUrls() == null ? List.of() :
                product.getPhotoUrls().stream()
                        .map(this::generateSecurePhotoUrl)
                        .toList();

        PriceDTO price = product.getPrice() != null
                ? new PriceDTO(product.getPrice(), toCurrency(product.getCurrency()))
                : null;

        return new ProductResponseDTO(
                product.getSlug(),
                product.getOwnerAliasName(),
                product.getOwnerAliasType(),
                product.isShowSeller(),
                product.getTitle(),
                product.getDescription(),
                product.getAdditionalInfo(),
                price,
                product.getProductType(),
                product.getPriceUnit(),
                product.getCategory(),
                product.getCondition(),
                product.getStatus(),
                product.getPlaceAliasName(),
                product.getPlaceName(),
                product.getAddressFormatted(),
                buildAddressResponseDTO(product),
                product.getContactPhone(),
                product.getContactEmail(),
                photoUrls,
                createdAt,
                updatedAt,
                product.getViewCount(),
                product.isNegotiable(),
                product.getDeliveryType(),
                product.getBedrooms(),
                product.getAreaM2(),
                product.getVehicleYear(),
                product.getMileageKm(),
                product.getBathrooms(),
                product.getPetFriendly(),
                product.getFurnished(),
                product.getParkingSpots()
        );
    }

    public Page<ProductResponseDTO> toResponsePage(Page<Product> page) {
        return page.map(this::toResponseDTO);
    }

    public ProductSummaryDTO toSummaryDTO(Product product) {
        String photoUrl = null;
        if (product.getPhotoUrls() != null && !product.getPhotoUrls().isEmpty()) {
            photoUrl = generateSecurePhotoUrl(product.getPhotoUrls().get(0));
        }

        PriceDTO price = product.getPrice() != null
                ? new PriceDTO(product.getPrice(), toCurrency(product.getCurrency()))
                : null;

        return new ProductSummaryDTO(
                product.getSlug(),
                product.getTitle(),
                photoUrl,
                price,
                product.getPriceUnit(),
                product.getProductType(),
                product.getCondition(),
                product.getStatus(),
                product.getCategory(),
                product.getAddressFormatted(),
                product.getDeliveryType(),
                product.isNegotiable(),
                product.getBedrooms(),
                product.getBathrooms(),
                product.getAreaM2(),
                product.getParkingSpots(),
                product.getVehicleYear(),
                product.getMileageKm()
        );
    }

    public Page<ProductSummaryDTO> toSummaryPage(Page<Product> page) {
        return page.map(this::toSummaryDTO);
    }

    private AddressResponseDTO buildAddressResponseDTO(Product product) {
        Address address = product.getAddress();
        if (address == null && product.getPlace() != null) {
            address = product.getPlace().getAddress();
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

    private String generateSecurePhotoUrl(String photoPath) {
        if (photoPath == null) return null;
        if (photoPath.startsWith("http://") || photoPath.startsWith("https://")) {
            return photoPath;
        }
        return storageGateway.generateTemporaryAccessUrl(photoPath, Duration.ofMinutes(5));
    }
}
