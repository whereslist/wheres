package com.whereslist.api.alias;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.shared.enumerator.AliasType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents an identifier for a public place, person etc.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "aliases", uniqueConstraints = {@UniqueConstraint(columnNames = {"aliasName"})})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "aliasName"})
public final class Alias implements Serializable {

    /**
     * The serialVersionUID.
     */
    @Serial
    private static final long serialVersionUID = -5274739887916532731L;

    /**
     * The unique identifier for the alias.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The ampersand symbol of an account.
     */
    private static final String AMPERSAND = "&";

    /**
     * The alias name.
     */
    @Column(length = 23, nullable = false, unique = true)
    @Length(min = 1, max = 23)
    @NotBlank(message = "The alias name cannot be blank")
    @Pattern(regexp = "^[\\p{L}\\p{N}]+$", message = "The alias name must contain only letters and numbers")
    private String aliasName;

    /**
     * The alias type (if is a place, person, event).
     */
    @Column(name = "alias_type", nullable = false)
    @Enumerated(EnumType.ORDINAL)
    @JsonIgnore
    private AliasType aliasType;

}
