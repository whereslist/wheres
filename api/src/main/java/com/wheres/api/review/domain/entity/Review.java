package com.wheres.api.review.domain.entity;

import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.shared.enumerator.PriceRange; // Import PriceRange
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import jakarta.persistence.Embedded;
import lombok.*;

import java.math.BigDecimal;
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
    private PriceRange priceRange;
    @Embedded
    private PriceEmbeddable averageSpent;
    private String commentary;
    private LocalDate createdAt;
    private LocalDate updatedAt;
    private Person person;
}
