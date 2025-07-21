package com.wheres.api.person.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wheres.api.account.infrastructure.persistence.AccountEntity;
import com.wheres.api.alias.infrastructure.persistence.AliasEntity;
import com.wheres.api.post.PostEntity;
import com.wheres.api.shared.infrastructure.persistence.ProfileEmbeddable;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "persons", indexes = @Index(name = "idx_name", columnList = "name"))
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(of = {"id"})
@ToString(of = {"id"})
public final class PersonEntity implements Serializable {

    /**
     * The serial version UID.
     */
    @Serial
    private static final long serialVersionUID = -7743987892433662397L;

    /**
     * The unique identifier of the entity.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The profile of the entity.
     * It contains the name, description, photo URL, and posts.
     */
    @Embedded
    @Valid
    private ProfileEmbeddable profile = new ProfileEmbeddable();

    /**
     * The alias of the entity.
     */
    @OneToOne(cascade = CascadeType.ALL, optional = false)
    @NotNull(message = "The alias cannot be null")
    @JoinColumn(name = "alias_id", referencedColumnName = "id")
    private AliasEntity aliasEntity;

    /**
     * The account of the person.
     */
    @JsonIgnore
    @NotNull(message = "The account cannot be null")
    @OneToOne
    @Valid
    private AccountEntity accountEntity;

    /**
     * The creation date of the person account. Must be in the past or present.
     */
    @Column(columnDefinition = "DATE", length = 10, nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @PastOrPresent(message = "The date of creation must be in the past or present.")
    private LocalDate createdAt;

    /**
     * The expiration date of the person account. The date is defined as six
     * years after the date of creation. Must be in the present or future.
     */
    @Column(columnDefinition = "DATE", length = 10, nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @FutureOrPresent(message = "The date of expiration must be in the future or present.")
    private LocalDate expiresAt;

    /**
     * (Optional) The posts of the entity.
     */
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<PostEntity> postEntities = new HashSet<>();

    /**
     * The default constructor of the person with the date of creation and expiration.
     */
    public PersonEntity() {
        this.createdAt = LocalDate.now();
        this.expiresAt = LocalDate.now().plusYears(6);
    }

}
