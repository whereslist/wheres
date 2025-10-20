package com.wheres.api.neighborhood.infrastructure.persistence;

import com.wheres.api.locality.infrastructure.persistence.LocalityEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The neighborhood where a resource is located.
 * Colloquial subcity features often referred to in local parlance. Unlike locality features, these typically lack
 * official status and may lack universally agreed-upon boundaries.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "neighborhoods")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class NeighborhoodEntity {

    /**
     * The unique identifier of the street.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the neighborhood.
     */
    @Column(length = 120, nullable = false)
    @Length(min = 1, max = 120)
    @NotBlank(message = "The name of the neighborhood cannot be blank")
    private String name;

    /**
     * (Optional) The locality of the neighborhood.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "locality_id")
    @Valid
    private LocalityEntity localityEntity;

}
