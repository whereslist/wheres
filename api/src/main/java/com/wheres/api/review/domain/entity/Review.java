package com.wheres.api.review.domain.entity;

import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.review.domain.model.ReviewedEntityType;
import com.wheres.api.shared.enumerator.PriceRange;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import jakarta.persistence.Embedded;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class Review {
    private UUID id;
    private Float rating;
    private Boolean recommends;
    private PriceRange priceRange;
    @Embedded
    private PriceEmbeddable averageSpent;
    private String commentary;
    private Instant createdAt;
    private LocalDate updatedAt;
    private Person person;
    /** Slug or alias name of the reviewed entity (place aliasName or service slug). */
    private String reviewedEntitySlug;
    /** Type of the reviewed entity. */
    private ReviewedEntityType reviewedEntityType;
}
