package com.whereslist.api.country.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.text.entity.Text;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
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
@ToString(of = {"id", "name"})
public final class Country implements Serializable {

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
     * The name of the country.
     */
    @Column(length = 30, nullable = false)
    @Length(min = 1, max = 30)
    @NotBlank(message = "The country name cannot be empty")
    @Getter(AccessLevel.NONE)
    private String name;

    /**
     * The text.
     */
    @JsonIgnore
    @OneToOne(cascade = CascadeType.PERSIST)
    private Text text;

    public String getName() {
        return this.text.getTextTranslated(name);
    }

}
