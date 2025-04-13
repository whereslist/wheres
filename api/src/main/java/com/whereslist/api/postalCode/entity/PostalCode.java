package com.whereslist.api.postalCode.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.country.entity.Country;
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
public final class PostalCode {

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
    @NotNull(message = "The country cannot be null")
    @Valid
    private Country country;
}
