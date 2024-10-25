package com.whereslist.api.nationality.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.country.entity.Country;
import com.whereslist.api.text.entity.Text;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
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
@ToString(of = {"id", "name"})
public final class Nationality implements Serializable {

    @Serial
    private static final long serialVersionUID = 8808867193740301436L;

    /**
     * The unique identifier of the nationality.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The nationality.
     */
    @Column(length = 60, nullable = false)
    @Length(min = 1, max = 60)
    @NotEmpty(message = "The nationality name cannot be empty")
    @Getter(AccessLevel.NONE)
    private String name;

    /**
     * The country of the nationality.
     */
    @ManyToOne(cascade = CascadeType.PERSIST)
    @Valid
    private Country country;

    @JsonIgnore
    @OneToOne(cascade = CascadeType.PERSIST)
    private Text text;

    public String getName() {
        return this.text.getTextTranslated(name);
    }

}
