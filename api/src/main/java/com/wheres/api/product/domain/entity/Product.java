package com.wheres.api.product.domain.entity;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.product.domain.model.DeliveryType;
import com.wheres.api.product.domain.model.Furnished;
import com.wheres.api.product.domain.model.PriceUnit;
import com.wheres.api.product.domain.model.ProductCategory;
import com.wheres.api.product.domain.model.ProductCondition;
import com.wheres.api.product.domain.model.ProductStatus;
import com.wheres.api.product.domain.model.ProductType;
import com.wheres.api.shared.feature.domain.entity.ContactInfo;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "slug", "ownerAlias"})
public class Product {

    private UUID id;
    private String slug;
    private UUID ownerAccountId;
    private Alias ownerAlias;

    private String title;
    private String description;
    private String additionalInfo;

    private BigDecimal price;
    private String currency;

    private ProductType productType;
    private PriceUnit priceUnit;

    private ProductCategory category;
    private ProductCondition condition;
    private ProductStatus status;

    private Place place;
    private Address address;

    private ContactInfo contactInfo;

    private boolean showSeller;
    private boolean listedOnProfile;

    private List<String> photoUrls;

    private Instant createdAt;
    private Instant updatedAt;
    private long viewCount;
    private boolean negotiable;
    private DeliveryType deliveryType;

    private Integer bedrooms;
    private Integer areaM2;
    private Integer vehicleYear;
    private Integer mileageKm;

    private Integer bathrooms;
    private Boolean petFriendly;
    private Furnished furnished;
    private Integer parkingSpots;

    public Product(
            UUID id,
            String slug,
            UUID ownerAccountId,
            Alias ownerAlias,
            String title,
            String description,
            String additionalInfo,
            BigDecimal price,
            String currency,
            ProductType productType,
            PriceUnit priceUnit,
            ProductCategory category,
            ProductCondition condition,
            ProductStatus status,
            Place place,
            Address address,
            ContactInfo contactInfo,
            boolean showSeller,
            boolean listedOnProfile,
            List<String> photoUrls,
            Instant createdAt,
            Instant updatedAt,
            long viewCount,
            boolean negotiable,
            DeliveryType deliveryType,
            Integer bedrooms,
            Integer areaM2,
            Integer vehicleYear,
            Integer mileageKm,
            Integer bathrooms,
            Boolean petFriendly,
            Furnished furnished,
            Integer parkingSpots) {

        if (ownerAccountId == null) throw new IllegalArgumentException("ownerAccountId cannot be null");
        if (ownerAlias == null) throw new IllegalArgumentException("ownerAlias cannot be null");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title cannot be blank");

        this.id = id;
        this.slug = slug;
        this.ownerAccountId = ownerAccountId;
        this.ownerAlias = ownerAlias;
        this.title = title;
        this.description = description;
        this.additionalInfo = additionalInfo;
        this.price = price;
        this.currency = currency != null ? currency : "USD";
        this.productType = productType != null ? productType : ProductType.SALE;
        this.priceUnit = priceUnit != null ? priceUnit : PriceUnit.TOTAL;
        this.category = category != null ? category : ProductCategory.GENERAL;
        this.condition = condition;
        this.status = status != null ? status : ProductStatus.ACTIVE;
        this.place = place;
        this.address = address;
        this.contactInfo = contactInfo != null ? contactInfo : new ContactInfo();
        this.showSeller = showSeller;
        this.listedOnProfile = listedOnProfile;
        this.photoUrls = photoUrls != null ? photoUrls : List.of();
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.updatedAt = updatedAt != null ? updatedAt : this.createdAt;
        this.viewCount = viewCount;
        this.negotiable = negotiable;
        this.deliveryType = deliveryType;
        this.bedrooms = bedrooms;
        this.areaM2 = areaM2;
        this.vehicleYear = vehicleYear;
        this.mileageKm = mileageKm;
        this.bathrooms = bathrooms;
        this.petFriendly = petFriendly;
        this.furnished = furnished;
        this.parkingSpots = parkingSpots;
    }

    public String getOwnerAliasName() {
        return ownerAlias != null ? ownerAlias.getAliasName() : null;
    }

    public AliasType getOwnerAliasType() {
        return ownerAlias != null ? ownerAlias.getAliasType() : null;
    }

    public String getPlaceName() {
        return place != null ? place.getName() : null;
    }

    public String getPlaceAliasName() {
        return place != null ? place.getAliasName() : null;
    }

    public String getAddressFormatted() {
        if (place != null) {
            Address eff = place.getEffectiveAddress();
            if (eff != null) return eff.getDisplayAddressOrFallback();
        }
        return address != null ? address.getDisplayAddressOrFallback() : null;
    }

    /**
     * Returns the effective address object (place address first, then direct address).
     */
    public Address getEffectiveAddress() {
        if (place != null) {
            Address eff = place.getEffectiveAddress();
            if (eff != null) return eff;
        }
        return address;
    }

    public void incrementViewCount() {
        this.viewCount++;
    }
}
