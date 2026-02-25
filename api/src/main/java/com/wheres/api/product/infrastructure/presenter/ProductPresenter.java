package com.wheres.api.product.infrastructure.presenter;

import com.wheres.api.product.application.dto.ProductResponseDTO;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.shared.feature.application.dto.PriceDTO;
import com.wheres.api.upload.domain.gateway.StorageGateway;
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
                product.isShowSeller(),
                product.getTitle(),
                product.getDescription(),
                price,
                product.getCondition(),
                product.getStatus(),
                product.getLocationLabel(),
                product.getContactPhone(),
                product.getContactEmail(),
                photoUrls,
                createdAt
        );
    }

    public Page<ProductResponseDTO> toResponsePage(Page<Product> page) {
        return page.map(this::toResponseDTO);
    }

    private Currency toCurrency(String code) {
        try {
            return Currency.getInstance(code != null ? code : "BRL");
        } catch (IllegalArgumentException e) {
            return Currency.getInstance("BRL");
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
