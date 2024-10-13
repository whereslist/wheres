package com.whereslist.api.language.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import org.hibernate.validator.constraints.Length;

/**
 * Represents all languages supported by the application. Each language is
 * assigned a two-letter abbreviation (ISO 639-1).
 *
 * @author Pedro Lucas
 * @since 1.0
 */
@Entity
@Table(name = "languages")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "languageCode")
@ToString(of = {"languageCode", "languageName"})
public final class Language {

    /**
     * The language code in accordance with ISO 639-1, e.g. "en" is English.
     */
    @Column(length = 2, name = "language_id", nullable = false)
    @Id
    @Length(min = 2, max = 2)
    @NotEmpty(message = "The language code cannot be empty")
    private String languageCode;

    /**
     * The language name.
     */
    @Column(length = 60, nullable = false)
    @Length(min = 1, max = 60)
    @NotEmpty(message = "The language name cannot be empty")
    private String languageName;

}
