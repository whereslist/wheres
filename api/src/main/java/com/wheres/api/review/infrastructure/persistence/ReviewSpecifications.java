package com.wheres.api.review.infrastructure.persistence;

import com.wheres.api.review.application.dto.ReviewListingFilter;
import com.wheres.api.review.domain.model.ReviewedEntityType;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import java.time.ZoneOffset;
import java.time.Instant;

public class ReviewSpecifications {

    public static Specification<ReviewEntity> forReviewedEntity(ReviewedEntityType type, String slug, ReviewListingFilter filter) {
        return (root, query, cb) -> {
            Predicate p = cb.conjunction();
            p = cb.and(p, cb.equal(root.get("reviewedEntityType"), type));
            p = cb.and(p, cb.equal(root.get("reviewedEntitySlug"), slug));

            if (filter != null) {
                if (filter.getQ() != null && !filter.getQ().isBlank()) {
                    String like = "%" + filter.getQ().trim().toLowerCase() + "%";
                    p = cb.and(p, cb.like(cb.lower(root.get("commentary")), like));
                }
                if (filter.getRating() != null) {
                    // Use SQL round() to mimic existing behavior
                    p = cb.and(p, cb.equal(cb.function("round", Integer.class, root.get("rating")), filter.getRating()));
                }
                if (filter.getPriceRange() != null) {
                    p = cb.and(p, cb.equal(root.get("priceRange"), filter.getPriceRange()));
                }
                if (filter.getDateFrom() != null) {
                    Instant from = filter.getDateFrom().atStartOfDay().toInstant(ZoneOffset.UTC);
                    p = cb.and(p, cb.greaterThanOrEqualTo(root.get("createdAt"), from));
                }
                if (filter.getDateTo() != null) {
                    Instant to = filter.getDateTo().atTime(23,59,59).toInstant(ZoneOffset.UTC);
                    p = cb.and(p, cb.lessThanOrEqualTo(root.get("createdAt"), to));
                }
            }

            return p;
        };
    }
}
