package com.whereslist.api.shared.infrastructure.persistence;

import com.whereslist.api.alias.infrastructure.persistence.AliasEntity;
import com.whereslist.api.post.entity.PostEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents a base profile entity in the system.
 * This class serves as a base for other profile entities, providing common attributes and behaviors.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@MappedSuperclass
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "aliasEntity", "description", "photoUrl"})
public abstract class BaseProfileEntity implements Serializable {

    /**
     * The unique identifier of the entity.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The alias of the entity.
     */
    @OneToOne(cascade = CascadeType.ALL)
    private AliasEntity aliasEntity;

    /**
     * The name of the entity.
     */
    @Column(length = 60, nullable = false)
    @Length(min = 1, max = 60)
    @NotBlank(message = "The name cannot be blank")
    private String name;

    /**
     * (Optional) The description of the entity.
     */
    @Column(length = 120)
    @Length(max = 120)
    private String description;

    /**
     * (Optional) The photo of the entity.
     */
    @Column(name = "photo_url")
    private String photoUrl;

    /**
     * (Optional) The posts of the entity.
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<PostEntity> postEntities = new HashSet<>();
}