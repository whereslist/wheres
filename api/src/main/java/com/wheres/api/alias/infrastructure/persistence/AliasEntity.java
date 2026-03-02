package com.wheres.api.alias.infrastructure.persistence;

import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.shared.validation.annotation.ValidAlias;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.util.UUID;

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
public class AliasEntity {
    /**
     * The unique identifier for the alias.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * The alias name.
     */
    @Column(length = 30, nullable = false, unique = true)
    @Length(min = 1, max = 30)
    @NotBlank(message = "The alias name cannot be blank")
    @ValidAlias
    private String aliasName;

    /**
     * The alias type (if is a place, person, event).
     */
    @Column(name = "alias_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private AliasType aliasType;
}
