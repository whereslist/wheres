package com.wheres.api.country.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wheres.api.text.infrastructure.persistence.TextEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;

/**
 * The country where a resource is located.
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
public class CountryEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 7301874205880331744L;

    /**
     * The unique identifier of the country.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Country code according to ISO 3166-1 alpha 2 e.g., US is the code for the United States of America.
     */
    @JsonIgnore
    @Column(length = 2, nullable = false)
    @Length(min = 2, max = 2)
    @NotBlank(message = "The country code cannot be empty")
    private String countryCodeAlpha2;

    /**
     * Country code according to ISO 3166-1 alpha 3 e.g., USA is the code for the United States of America.
     */
    @JsonIgnore
    @Column(length = 3, nullable = false)
    @Length(min = 3, max = 3)
    @NotBlank(message = "The country code cannot be empty")
    private String countryCodeAlpha3;

    /**
     * The text.
     */
    @JsonIgnore
    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true, optional = false)
    @JoinColumn(name = "text_id", nullable = false)
    @Valid
    private TextEntity textEntity;

}
