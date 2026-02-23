package com.wheres.api.product.domain.entity;

import com.wheres.api.product.domain.model.ProductCondition;
import com.wheres.api.product.domain.model.ProductStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "slug", "ownerAliasName"})
public class Product {

    private UUID id;
    private String slug;
    private UUID ownerAccountId;
    private String ownerAliasName;

    private String title;
    private String description;

    private BigDecimal price;
    private String currency;

    private ProductCondition condition;
    private ProductStatus status;

    private String locationLabel;
    private String contactPhone;
    private String contactEmail;

    private boolean showSeller;
    private boolean listedOnProfile;

    private List<String> photoUrls;

    private Instant createdAt;

    public Product(
            UUID id,
            String slug,
            UUID ownerAccountId,
            String ownerAliasName,
            String title,
            String description,
            BigDecimal price,
            String currency,
            ProductCondition condition,
            ProductStatus status,
            String locationLabel,
            String contactPhone,
            String contactEmail,
            boolean showSeller,
            boolean listedOnProfile,
            List<String> photoUrls,
            Instant createdAt) {

        if (ownerAccountId == null) throw new IllegalArgumentException("ownerAccountId cannot be null");
        if (ownerAliasName == null || ownerAliasName.isBlank()) throw new IllegalArgumentException("ownerAliasName cannot be blank");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title cannot be blank");
        if (condition == null) throw new IllegalArgumentException("condition cannot be null");

        this.id = id;
        this.slug = slug;
        this.ownerAccountId = ownerAccountId;
        this.ownerAliasName = ownerAliasName;
        this.title = title;
        this.description = description;
        this.price = price;
        this.currency = currency != null ? currency : "BRL";
        this.condition = condition;
        this.status = status != null ? status : ProductStatus.ACTIVE;
        this.locationLabel = locationLabel;
        this.contactPhone = contactPhone;
        this.contactEmail = contactEmail;
        this.showSeller = showSeller;
        this.listedOnProfile = listedOnProfile;
        this.photoUrls = photoUrls != null ? photoUrls : List.of();
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }
}
