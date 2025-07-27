package com.wheres.api.text.infrastructure.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.wheres.api.translation.infrastructure.persistence.TranslationEntity;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the text to be translated.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "texts")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class TextEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 701250980332247154L;

    /**
     * The unique identifier of the text.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The default text in the base language.
     */
    @Column(name = "default_text", nullable = false)
    private String defaultText;

    /**
     * The translations of the text.
     */
    @JsonIgnore
    @OneToMany(
            cascade = CascadeType.ALL,
            mappedBy = "textEntity",
            fetch = FetchType.LAZY,
            orphanRemoval = true
    )
    private List<TranslationEntity> translationEntities = new ArrayList<>();
}
