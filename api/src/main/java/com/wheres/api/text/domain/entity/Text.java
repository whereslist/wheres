package com.wheres.api.text.domain.entity;

import com.wheres.api.translation.domain.entity.Translation;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class Text implements Serializable {
    @Serial
    private static final long serialVersionUID = 7301874205880331744L;
    private Long id;
    private String defaultText;
    private List<Translation> translations = new ArrayList<>();

    /**
     * Translates the default text to the requested locale.
     * If there is no translation, return the default text.
     *
     * @param targetLocale The locale to which the text should be translated.
     * @return The translated text or the default text.
     */
    public String translate(Locale targetLocale) {
        if (targetLocale == null) {
            return this.defaultText;
        }

        return findTranslation(targetLocale.toLanguageTag())
                .or(() -> findTranslation(targetLocale.getLanguage()))
                .orElse(this.defaultText);
    }

    /**
     * Finds a translation by language code.
     */
    private Optional<String> findTranslation(String languageCode) {
        return this.translations.stream()
                .filter(translation -> translation.getLanguage().getLanguageCode().equalsIgnoreCase(languageCode))
                .map(Translation::getName)
                .findFirst();
    }
}
