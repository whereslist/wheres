package com.wheres.api.language.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;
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
public final class LanguageEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 4085002787332550456L;

    /**
     * The language code in accordance with BCP 47 (Best Current Practice), e.g. "en-US" is American English.
     */
    @Column(length = 5, name = "language_id", nullable = false)
    @Id
    private String languageCode;

    /**
     * The language name.
     */
    @Column(length = 60, nullable = false)
    @Length(min = 1, max = 60)
    @NotEmpty(message = "The language name cannot be empty")
    private String languageName;

}
