package com.whereslist.api.review.entity;

import com.whereslist.api.shared.enumerator.PriceRange;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

/**
 * The review about a resource given by a person. Can be null.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "reviews")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public final class Review {

    /**
     * The unique identifier of the review.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The rating between 1 and 10 given by a person.
     */
    @Max(value = 10, message = "The score must be at most 10")
    @Min(value = 1, message = "The score must be at least 1")
    private Integer rating;

    /**
     * (Optional) The price range given by a person.
     */
    @Column(length = 20)
    @Enumerated(EnumType.STRING)
    private PriceRange priceRange;

    /**
     * A commentary given by a person, with a max limit of 120 characters.
     */
    private String commentary;
}