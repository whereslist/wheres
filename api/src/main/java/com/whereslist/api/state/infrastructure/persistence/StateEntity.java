package com.whereslist.api.state.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.country.infrastructure.persistence.CountryEntity;
import com.whereslist.api.translation.infrastructure.persistence.TextEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * The state where a resource is located.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "states")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public final class StateEntity {

    /**
     * The unique identifier of the state.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the state.
     */
    @Column(length = 30, nullable = false)
    @Length(min = 1, max = 30)
    @NotBlank(message = "The state cannot be blank")
    private String name;

    @JsonIgnore
    private int initialPostalCodeRange;

    @JsonIgnore
    private int finalPostalCodeRange;

    /**
     * The text.
     */
    @JsonIgnore
    @OneToOne
    private TextEntity textEntity;

    /**
     * The country of the state.
     */
    @ManyToOne(optional = false)
    @NotNull(message = "The country cannot be null")
    @Valid
    private CountryEntity countryEntity;
}