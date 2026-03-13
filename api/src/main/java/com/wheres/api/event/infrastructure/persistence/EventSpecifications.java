package com.wheres.api.event.infrastructure.persistence;

import com.wheres.api.event.application.dto.EventListingFilter;
import com.wheres.api.event.domain.model.EventStatus;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

public class EventSpecifications {

    public static Specification<EventEntity> listedByOwnerAliasWithFilter(String ownerAlias, EventListingFilter filter) {
        return (root, query, cb) -> {
            if (query.getResultType() != Long.class) {
                root.fetch("aliasEntity");
                root.fetch("ownerAlias", JoinType.LEFT);
            }
            Predicate p = cb.conjunction();
            p = cb.and(p, cb.equal(root.get("ownerAlias").get("aliasName"), ownerAlias));
            p = cb.and(p, cb.isTrue(root.get("listedOnProfile")));

            if (filter != null) {
                if (filter.getQ() != null && !filter.getQ().isBlank()) {
                    String like = "%" + filter.getQ().trim().toLowerCase() + "%";
                    p = cb.and(p, cb.or(
                            cb.like(cb.lower(root.get("profile").get("name")), like),
                            cb.like(cb.lower(root.get("profile").get("description")), like)
                    ));
                }
                if (filter.getDateFrom() != null) {
                    p = cb.and(p, cb.greaterThanOrEqualTo(root.get("startDate"), filter.getDateFrom().atStartOfDay()));
                }
                if (filter.getDateTo() != null) {
                    p = cb.and(p, cb.lessThanOrEqualTo(root.get("startDate"), filter.getDateTo().atTime(23,59,59)));
                }
                if (filter.getStatus() != null && !filter.getStatus().isBlank()) {
                    try {
                        EventStatus status = EventStatus.valueOf(filter.getStatus());
                        p = cb.and(p, cb.equal(root.get("status"), status));
                    } catch (IllegalArgumentException ignored) {}
                }
            }
            return p;
        };
    }
}
