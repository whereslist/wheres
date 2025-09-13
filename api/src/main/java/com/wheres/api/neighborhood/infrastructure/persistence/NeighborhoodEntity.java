package com.wheres.api.neighborhood.infrastructure.persistence;

import com.wheres.api.locality.infrastructure.persistence.LocalityEntity;
import com.wheres.api.text.infrastructure.persistence.TextEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * The neighborhood where a resource is located.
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
     * The text.
     */
    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true, optional = false)
    @JoinColumn(name = "text_id", nullable = false)
    @Valid
    private TextEntity textEntity;

    /**
     * The locality of the neighborhood.
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "locality_id", nullable = false)
    @NotNull(message = "The locality cannot be null")
    @Valid
    private LocalityEntity localityEntity;
}
