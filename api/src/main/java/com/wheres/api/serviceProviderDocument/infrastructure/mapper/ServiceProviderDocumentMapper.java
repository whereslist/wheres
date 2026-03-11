package com.wheres.api.serviceProviderDocument.infrastructure.mapper;

import com.wheres.api.serviceProviderDocument.domain.entity.ServiceProviderDocument;
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.review.domain.entity.ReviewSummary;
import com.wheres.api.service.domain.entity.Service;
import org.springframework.stereotype.Component;
import org.springframework.data.elasticsearch.core.geo.GeoPoint;

import java.util.List;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;

@Component
public class ServiceProviderDocumentMapper {

    public ServiceProviderDocument toDocument(ServiceProvider profile, List<Service> services) {
        ServiceProviderDocument doc = new ServiceProviderDocument();
        doc.setId(profile.getId());
        doc.setAliasName(profile.getAliasName());
        doc.setName(profile.getName());
        doc.setDescription(profile.getDescription());
        doc.setTags(profile.getTags());
        doc.setPhotoUrl(profile.getPhotoUrl());
        doc.setAvailabilityNote(profile.getAvailabilityNote());
        if (profile.getStartingPrice() != null) {
            if (profile.getStartingPrice().getPrice() != null) {
                doc.setStartingPrice(profile.getStartingPrice().getPrice().doubleValue());
            }
            if (profile.getStartingPrice().getCurrency() != null) {
                doc.setCurrency(profile.getStartingPrice().getCurrency().getCurrencyCode());
            }
        }

        if (profile.getAddress() != null) {
            // Address, latitude, longitude omitted: not present in ServiceProviderDocument
            if (profile.getAddress().getLatitude() != null && profile.getAddress().getLongitude() != null) {
                doc.setLocation(new GeoPoint(
                        profile.getAddress().getLatitude().doubleValue(),
                        profile.getAddress().getLongitude().doubleValue()
                ));
            }
        }

        // Aggregate review score from services
        if (services != null && !services.isEmpty()) {
            int totalReviews = 0;
            double weightedScore = 0.0;
            for (Service service : services) {
                ReviewSummary summary = service.getReviewSummary();
                if (summary == null) continue;
                int qty = summary.getReviewsQuantity() != null ? summary.getReviewsQuantity() : 0;
                if (qty == 0) continue;
                totalReviews += qty;
                if (summary.getScore() != null) {
                    weightedScore += summary.getScore() * qty;
                }
            }
            if (totalReviews > 0) {
                doc.setReviewsCount(totalReviews);
                doc.setRating(weightedScore / totalReviews);
            }
        }

        return doc;
    }
}
