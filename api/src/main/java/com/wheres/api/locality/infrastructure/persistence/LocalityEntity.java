package com.wheres.api.locality.infrastructure.persistence;

import com.wheres.api.city.infrastructure.persistence.CityEntity;
import com.wheres.api.text.infrastructure.persistence.TextEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The locality where a resource is located.
 * Official subcity features present in countries where such an additional administrative layer is used
 * in postal addressing, or where such features are commonly referred to in local parlance. Examples include city
 * districts in Brazil and Chile and arrondissements in France.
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
     * The name of the locality.
     */
    @Column(length = 60, nullable = false)
    @Length(min = 1, max = 60)
    @NotBlank(message = "The name of the locality cannot be blank")
    private String name;

    /**
     * The city of the locality.
     */
    @ManyToOne(optional = false)
    @JoinColumn(name = "city_id", nullable = false)
    @NotNull(message = "The city cannot be null")
    @Valid
    private CityEntity cityEntity;

}
