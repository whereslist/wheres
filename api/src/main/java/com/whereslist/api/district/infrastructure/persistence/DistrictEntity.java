package com.whereslist.api.district.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.city.infrastructure.persistence.CityEntity;
import com.whereslist.api.translation.infrastructure.persistence.TextEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The district where a resource is located.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "districts")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class DistrictEntity {

    /**
     * The unique identifier of the district.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * (Optional) The name of the district.
     */
    @Column(length = 60)
    @Length(min = 1, max = 60)
    @NotBlank(message = "The city cannot be empty")
    private String name;

    /**
     * The text.
     */
    @JsonIgnore
    @OneToOne
    private TextEntity textEntity;

    /**
     * The city of the district.
     */
    @ManyToOne(optional = false)
    @NotNull(message = "The city cannot be null")
    @Valid
    private CityEntity cityEntity;

}
