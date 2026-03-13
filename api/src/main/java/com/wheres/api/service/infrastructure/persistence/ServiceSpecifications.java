package com.wheres.api.service.infrastructure.persistence;

import com.wheres.api.service.application.dto.ServiceListingFilter;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.util.UUID;

public class ServiceSpecifications {

    public static Specification<ServiceEntity> listedByOwnerAliasWithFilter(String ownerAlias, ServiceListingFilter filter) {
        return (root, query, cb) -> {
            if (query.getResultType() != Long.class) {
                // fetch associations for summary view
                try {
                    root.fetch("photos", JoinType.LEFT);
                } catch (Exception ignored) {}
                try {
                    root.fetch("ownerAlias", JoinType.LEFT);
                } catch (Exception ignored) {}
                try {
                    root.fetch("categoryEntity", JoinType.LEFT);
                } catch (Exception ignored) {}
            }

            Predicate p = cb.conjunction();
            p = cb.and(p, cb.equal(root.get("ownerAlias").get("aliasName"), ownerAlias));
            p = cb.and(p, cb.isTrue(root.get("listedOnProfile")));

            if (filter != null) {
                if (filter.getQ() != null && !filter.getQ().isBlank()) {
                    String like = "%" + filter.getQ().trim().toLowerCase() + "%";
                    p = cb.and(p, cb.or(
                            cb.like(cb.lower(root.get("title")), like),
                            cb.like(cb.lower(root.get("description")), like)
                    ));
                }
                if (filter.getCategoryId() != null && !filter.getCategoryId().isBlank()) {
                    try {
                        UUID cat = UUID.fromString(filter.getCategoryId());
                        p = cb.and(p, cb.equal(root.get("categoryEntity").get("id"), cat));
                    } catch (IllegalArgumentException ignored) {}
                }
                if (filter.getPriceMin() != null) {
                    p = cb.and(p, cb.greaterThanOrEqualTo(root.get("price").get("price"), filter.getPriceMin()));
                }
                if (filter.getPriceMax() != null) {
                    p = cb.and(p, cb.lessThanOrEqualTo(root.get("price").get("price"), filter.getPriceMax()));
                }
                if (filter.getStatus() != null && !filter.getStatus().isBlank()) {
                    try {
                        var status = com.wheres.api.service.domain.model.ServiceStatus.valueOf(filter.getStatus());
                        p = cb.and(p, cb.equal(root.get("status"), status));
                    } catch (IllegalArgumentException ignored) {}
                }
            }

            return p;
        };
    }
}
