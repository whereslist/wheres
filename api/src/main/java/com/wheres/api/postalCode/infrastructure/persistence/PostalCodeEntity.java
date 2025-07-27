package com.wheres.api.postalCode.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "postal_codes", uniqueConstraints = {@UniqueConstraint(columnNames = {"code", "country_id"})})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "code"})
public class PostalCodeEntity {

    /**
     * The unique identifier of the postal code.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The postal code.
     */
    private String code;

    /**
     * The country of the postal code.
     */
    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    @NotNull(message = "The country cannot be null")
    @Valid
    private CountryEntity countryEntity;
}
