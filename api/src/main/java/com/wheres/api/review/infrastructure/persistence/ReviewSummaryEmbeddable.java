package com.wheres.api.review.infrastructure.persistence;

import com.wheres.api.shared.enumerator.PriceRange;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the evaluation information for a resource. The evaluation contains
 * the average score, median average spent, derived price range, and a list of reviews given by
 * a user.
 * Can be null.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ReviewSummaryEmbeddable {

    /**
     * (Optional) The reviews given by the clients.
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<ReviewEntity> reviewEntities = new ArrayList<>();

    /**
     * (Optional) The average of the ratings from the reviews.
     */
    @Max(value = 5, message = "The score must be at most 5")
    private Float score;

    /**
     * (Optional) The median of the average spent from the reviews.
     */
    @Column(precision = 10, scale = 2)
    private BigDecimal averageSpent;

    /**
     * (Optional) The price range derived from the median average spent.
     */
    @Column(length = 20)
    private PriceRange priceRange;

    /**
     * (Optional) The percentage of reviewers who recommend this resource.
     */
    @Column(name = "recommendation_percentage")
    private Double recommendationPercentage;

}
