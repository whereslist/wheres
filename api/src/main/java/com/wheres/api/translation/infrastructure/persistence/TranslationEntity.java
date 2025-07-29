package com.wheres.api.translation.infrastructure.persistence;

import com.wheres.api.language.infrastructure.persistence.LanguageEntity;
import com.wheres.api.text.infrastructure.persistence.TextEntity;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents a translation of a text.
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(
        name = "translations",
        indexes = {
                @Index(name = "idx_translation_text_language", columnList = "text_id, language_id")
        }
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class TranslationEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = -7104782830191603009L;

    /**
     * The unique identifier of the translation.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The text to be translated.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "text_id")
    private TextEntity textEntity;

    /**
     * The language of the translation.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "language_id")
    private LanguageEntity languageEntity;

    /**
     * The translation of a text.
     */
    private String name;

}

