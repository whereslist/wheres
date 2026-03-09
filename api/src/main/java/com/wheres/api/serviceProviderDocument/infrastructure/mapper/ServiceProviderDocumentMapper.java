package com.wheres.api.serviceProviderDocument.infrastructure.mapper;

import com.wheres.api.serviceProviderDocument.domain.entity.ServiceProviderDocument;
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.review.domain.entity.ReviewSummary;
import com.wheres.api.service.domain.entity.Service;
import org.springframework.stereotype.Component;

import java.util.List;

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
        doc.setLanguages(profile.getLanguages());
        doc.setAvailabilityNote(profile.getAvailabilityNote());
        doc.setResponseTimeNote(profile.getResponseTimeNote());
        doc.setContactPhone(profile.getContactPhone());
        doc.setContactEmail(profile.getContactEmail());
        doc.setAbout(profile.getAbout());
        doc.setGalleryUrls(profile.getGalleryUrls());
        doc.setSocialLinks(profile.getSocialLinks());
        doc.setExperienceYears(profile.getExperienceYears());

        if (profile.getAddress() != null) {
            doc.setAddress(profile.getAddress().getFormattedAddress());
            if (profile.getAddress().getLatitude() != null) {
                doc.setLatitude(profile.getAddress().getLatitude().doubleValue());
            }
            if (profile.getAddress().getLongitude() != null) {
                doc.setLongitude(profile.getAddress().getLongitude().doubleValue());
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
