package com.wheres.api.text.infrastructure.persistence;

import com.wheres.api.translation.infrastructure.persistence.TranslationEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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
public class TextEntity {
    /**
     * The unique identifier of the text.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    /**
     * The default text in the base language.
     */
    @Column(name = "default_text", nullable = false)
    private String defaultText;

    /**
     * The translations of the text.
     */
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "textEntity", fetch = FetchType.LAZY, orphanRemoval = true)
    private List<TranslationEntity> translationEntities = new ArrayList<>();
}
