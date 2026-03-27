package com.wheres.api.product.infrastructure.persistence;

import com.wheres.api.address.infrastructure.persistence.AddressEntity;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.place.infrastructure.persistence.PlaceEntity;
import com.wheres.api.product.domain.model.DeliveryType;
import com.wheres.api.product.domain.model.Furnished;
import com.wheres.api.product.domain.model.PriceUnit;
import com.wheres.api.product.domain.model.ProductCategory;
import com.wheres.api.product.domain.model.ProductCondition;
import com.wheres.api.product.domain.model.ProductStatus;
import com.wheres.api.product.domain.model.ProductType;
import com.wheres.api.shared.feature.infrastructure.persistence.ContactInfoEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "products", indexes = {
        @Index(name = "idx_products_slug", columnList = "slug"),
        @Index(name = "idx_products_owner_account", columnList = "owner_account_id"),
        @Index(name = "idx_products_owner_alias", columnList = "owner_alias_id"),
        @Index(name = "idx_products_active_listing", columnList = "listed_on_profile, status, created_at")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 300)
    private String slug;

    @Column(name = "owner_account_id", nullable = false)
    private UUID ownerAccountId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_alias_id", nullable = false)
    private AliasEntity ownerAlias;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "additional_info", columnDefinition = "TEXT")
    private String additionalInfo;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "price", column = @Column(name = "price", precision = 12, scale = 2)),
            @AttributeOverride(name = "currency", column = @Column(name = "currency", length = 3))
    })
    private PriceEmbeddable price;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_type", nullable = false, length = 10)
    private ProductType productType = ProductType.SALE;

    @Enumerated(EnumType.STRING)
    @Column(name = "price_unit", nullable = false, length = 10)
    private PriceUnit priceUnit = PriceUnit.TOTAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20)
    private ProductCategory category = ProductCategory.GENERAL;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private ProductCondition condition;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ProductStatus status;

    @JoinColumn(name = "place_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private PlaceEntity placeEntity;

    @JoinColumn(name = "address_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private AddressEntity addressEntity;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "contact_info_id")
    private ContactInfoEntity contactInfo;

    @Column(name = "show_seller", nullable = false)
    private boolean showSeller;

    @Column(name = "listed_on_profile", nullable = false)
    private boolean listedOnProfile;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("displayOrder ASC")
    private List<ProductPhotoEntity> photos = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "view_count", nullable = false)
    private long viewCount = 0;

    @Column(name = "negotiable", nullable = false)
    private boolean negotiable = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_type", length = 10)
    private DeliveryType deliveryType;

    @Column(name = "bedrooms")
    private Integer bedrooms;

    @Column(name = "area_m2")
    private Integer areaM2;

    @Column(name = "vehicle_year")
    private Integer vehicleYear;

    @Column(name = "mileage_km")
    private Integer mileageKm;

    @Column(name = "bathrooms")
    private Integer bathrooms;

    @Column(name = "pet_friendly")
    private Boolean petFriendly;

    @Enumerated(EnumType.STRING)
    @Column(name = "furnished", length = 20)
    private Furnished furnished;

    @Column(name = "parking_spots")
    private Integer parkingSpots;
}
