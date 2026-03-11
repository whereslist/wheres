package com.wheres.api.productDocument.infrastructure.mapper;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.productDocument.domain.entity.ProductDocument;
import org.springframework.stereotype.Component;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

@Component
public class ProductDocumentMapper {

    public ProductDocument toDocument(Product product) {
        String photoUrl = product.getPhotoUrls() != null && !product.getPhotoUrls().isEmpty()
                ? product.getPhotoUrls().get(0) : null;

        Double latitude = null;
        Double longitude = null;
        GeoPoint location = null;
        Address eff = product.getEffectiveAddress();
        if (eff != null) {
            if (eff.getLatitude() != null) latitude = eff.getLatitude().doubleValue();
            if (eff.getLongitude() != null) longitude = eff.getLongitude().doubleValue();
            if (eff.getLatitude() != null && eff.getLongitude() != null) {
                location = new GeoPoint(eff.getLatitude().doubleValue(), eff.getLongitude().doubleValue());
            }
        }

        return new ProductDocument(
                product.getId(),
                product.getSlug(),
                product.getOwnerAliasName(),
                product.getTitle(),
                product.getDescription(),
                photoUrl,
                product.getPrice() != null ? product.getPrice().doubleValue() : null,
                product.getCurrency(),
                product.getCondition() != null ? product.getCondition().name() : null,
                product.getStatus() != null ? product.getStatus().name() : null,
                product.getAddressFormatted(),
                latitude,
                longitude,
                product.getCategory() != null ? product.getCategory().name() : null,
                product.getProductType() != null ? product.getProductType().name() : null,
                product.getPriceUnit() != null ? product.getPriceUnit().name() : null,
                product.getBedrooms(),
                product.getAreaM2(),
                product.getVehicleYear(),
                product.getMileageKm(),
                product.getBathrooms(),
                product.getPetFriendly(),
                product.getFurnished() != null ? product.getFurnished().name() : null,
                product.getParkingSpots(),
                location
        );
    }
}
