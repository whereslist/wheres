package com.wheres.api.serviceDocument.infrastructure.mapper;

import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.serviceDocument.domain.entity.ServiceDocument;
import org.springframework.stereotype.Component;

@Component
public class ServiceDocumentMapper {

    public ServiceDocument toDocument(Service service) {
        String photoUrl = service.getPhotoUrls() != null && !service.getPhotoUrls().isEmpty()
                ? service.getPhotoUrls().get(0) : null;

        Double rating = null;
        if (service.getReviewSummary() != null && service.getReviewSummary().getScore() != null) {
            rating = service.getReviewSummary().getScore().doubleValue();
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
                rating
        );
    }
}
