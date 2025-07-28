package com.wheres.api.nationality.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wheres.api.country.infrastructure.persistence.CountryEntity;
import com.wheres.api.text.infrastructure.persistence.TextEntity;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents all nationalities supported by the application.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "nationalities")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class NationalityEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 8808867193740301436L;

    /**
     * The unique identifier of the nationality.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The country of the nationality.
     */
    @ManyToOne
    @JoinColumn(name = "country_id", nullable = false)
    @Valid
    private CountryEntity countryEntity;

    @JsonIgnore
    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true, optional = false)
    @JoinColumn(name = "text_id", nullable = false)
    @Valid
    private TextEntity textEntity;

}
