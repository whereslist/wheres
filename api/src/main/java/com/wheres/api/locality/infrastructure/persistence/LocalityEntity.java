package com.wheres.api.locality.infrastructure.persistence;

import com.wheres.api.city.infrastructure.persistence.CityEntity;
import com.wheres.api.text.infrastructure.persistence.TextEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * The locality where a resource is located.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "localities")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class LocalityEntity {

    /**
     * The unique identifier of the locality.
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
     * The city of the locality.
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "city_id", nullable = false)
    @NotNull(message = "The city cannot be null")
    @Valid
    private CityEntity cityEntity;

}
