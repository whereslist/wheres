package com.wheres.api.country.infrastructure.persistence;

import com.wheres.api.text.infrastructure.persistence.TextEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.NaturalId;
import org.hibernate.validator.constraints.Length;

import java.util.UUID;

/**
 * The country where a resource is located.
 * Generally recognized countries or, in some cases like Hong Kong, an area of quasi-national administrative
 * status that has a designated country code under ISO 3166-1.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "countries")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class CountryEntity {
    /**
     * The unique identifier of the country.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /**
     * Country code, according to ISO 3166-1 alpha 2 e.g., "US" is the code for the United States of America.
     * Some codes are not unique, since some territories share the same alpha-2 code.
     */
    @Column(length = 2, nullable = false)
    @Length(min = 2, max = 2)
    @NotBlank(message = "The country code cannot be empty")
    private String countryCodeAlpha2;

    /**
     * Country code according to ISO 3166-1 alpha-3 (e.g., "USA").
     * Although the official alpha-3 code is three letters, some systems
     * use extended or exceptional codes. Examples: "GB-ENG" (regional),
     * or creations like "GG-HRM". This field accepts codes
     * with length between 3 and 6 characters to accommodate those cases.
     */
    @Column(length = 3, nullable = false, unique = true)
    @Length(min = 3, max = 6)
    @NaturalId
    @NotBlank(message = "The country code cannot be empty")
    private String countryCodeAlpha3;

    /**
     * The text.
     */
    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true, optional = false)
    @JoinColumn(name = "text_id", nullable = false)
    @NotNull(message = "The text cannot be null")
    @Valid
    private TextEntity textEntity;

}
