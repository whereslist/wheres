package com.wheres.api.serviceDocument.infrastructure.mapper;

import com.wheres.api.address.domain.entity.Address;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.serviceDocument.domain.entity.ServiceDocument;
import org.springframework.stereotype.Component;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

@Component
public class ServiceDocumentMapper {

    public ServiceDocument toDocument(Service service) {
        String photoUrl = service.getPhotoUrls() != null && !service.getPhotoUrls().isEmpty()
                ? service.getPhotoUrls().get(0) : null;

        Double rating = null;
        if (service.getReviewSummary() != null && service.getReviewSummary().getScore() != null) {
            rating = service.getReviewSummary().getScore().doubleValue();
        }

        GeoPoint location = null;
        Address eff = service.getEffectiveAddress();
        if (eff != null && eff.getLatitude() != null && eff.getLongitude() != null) {
            location = new GeoPoint(eff.getLatitude().doubleValue(), eff.getLongitude().doubleValue());
        }

        return new ServiceDocument(
                service.getId(),
                service.getSlug(),
                service.getOwnerAliasName(),
                service.getTitle(),
                service.getDescription(),
                photoUrl,
                service.getPrice() != null ? service.getPrice().doubleValue() : null,
                service.getCurrency(),
                service.getPriceUnit() != null ? service.getPriceUnit().name() : null,
                service.getStatus() != null ? service.getStatus().name() : null,
                service.getMode() != null ? service.getMode().name() : null,
                service.getAddressFormatted(),
                rating,
                location
        );
    }
}
