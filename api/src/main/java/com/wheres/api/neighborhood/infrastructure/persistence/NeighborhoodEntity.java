package com.wheres.api.neighborhood.infrastructure.persistence;

import com.wheres.api.locality.infrastructure.persistence.LocalityEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
    @Column(length = 60, nullable = false)
    @Length(min = 1, max = 60)
    @NotBlank(message = "The name of the neighborhood cannot be blank")
    private String name;

    /**
     * The locality of the neighborhood.
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "locality_id", nullable = false)
    @NotNull(message = "The locality cannot be null")
    @Valid
    private LocalityEntity localityEntity;

}
