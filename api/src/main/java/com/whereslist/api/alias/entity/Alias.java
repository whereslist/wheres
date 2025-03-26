package com.whereslist.api.alias.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.shared.validation.annotation.ValidAlias;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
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
@Table(
        name = "aliases",
        indexes = @Index(name = "idx_alias_name", columnList = "aliasName"),
        uniqueConstraints = {@UniqueConstraint(columnNames = {"aliasName"})}
)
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
     * The ampersand symbol of an alias.
     */
    private static final String AMPERSAND = "&";

    /**
     * The unique identifier for the alias.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The alias name.
     */
    @Column(length = 23, nullable = false, unique = true)
    @Length(min = 1, max = 23)
    @NotBlank(message = "The alias name cannot be blank")
    @ValidAlias
    private String aliasName;

    /**
     * The alias type (if is a place, person, event).
     */
    @Column(name = "alias_type", nullable = false)
    @Enumerated(EnumType.ORDINAL)
    @JsonIgnore
    private AliasType aliasType;

    /**
     * Gets the alias name with the alias symbol, in this case, the ampersand.
     *
     * @return the alias name with the ampersand, e.g: &wheres.
     */
    @JsonIgnore
    public String getAliasNameWithAmpersand() {
        return AMPERSAND + this.aliasName;
    }

}
