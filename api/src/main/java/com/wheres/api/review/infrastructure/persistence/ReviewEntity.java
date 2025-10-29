package com.wheres.api.review.infrastructure.persistence;

import com.wheres.api.person.infrastructure.persistence.PersonEntity;
import com.wheres.api.shared.enumerator.PriceRange;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.util.UUID;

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
public class ReviewEntity {

    /**
     * The unique identifier of the review.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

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
     * (Optional) A commentary given by a person, with a max limit of 120 characters.
     */
    private String commentary;

    /**
     * The person who made the review.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "person_id", nullable = false)
    private PersonEntity personEntity;
}