package com.wheres.api.review.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.wheres.api.person.infrastructure.persistence.PersonEntity;
import com.wheres.api.shared.feature.infrastructure.persistence.PriceEmbeddable;
import com.wheres.api.shared.enumerator.PriceRange;
import jakarta.persistence.*;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PastOrPresent;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.math.BigDecimal;
import java.time.LocalDate;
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
     * The note between 1 and 5 given by a person.
     */
    @Max(value = 5, message = "The note must be at most 5")
    @Min(value = 1, message = "The note must be at least 1")
    private Float rating;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PriceRange priceRange;

    /**
     * (Optional) The average amount spent by the person.
     */
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "price", column = @Column(name = "average_spent", precision = 10, scale = 2)),
            @AttributeOverride(name = "currency", column = @Column(name = "average_spent_currency", length = 3))
        })
    PriceEmbeddable averageSpent;

    /**
     * (Optional) A commentary given by a person, with a max limit of 150 characters.
     */
    @Column(length = 150)
    @Length(max = 150, message = "The commentary must have at most 150 characters")
    private String commentary;

    /**
     * The creation date of the review. Must be in the past or present.
     */
    @Column(columnDefinition = "DATE", length = 10, nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @PastOrPresent(message = "The date of creation must be in the past or present.")
    private LocalDate createdAt;

    /**
     * (Optional) The last update date of the review. Must be in the future or present.
     */
    @Column(columnDefinition = "DATE", length = 10)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @FutureOrPresent(message = "The date of update must be in the future or present.")
    private LocalDate updatedAt;

    /**
     * The person who made the review.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "person_id", nullable = false)
    private PersonEntity personEntity;
}
