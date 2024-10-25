package com.whereslist.api.text.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.whereslist.api.translation.entity.Translation;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.context.i18n.LocaleContextHolder;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
public final class Text implements Serializable {

    @Serial
    private static final long serialVersionUID = 701250980332247154L;

    /**
     * The unique identifier of the text.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The translations of the text.
     */
    @JsonIgnore
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "text", fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Translation> translations = new ArrayList<>();

    public String getTextTranslated(String name) {
        return Optional.ofNullable(getTranslation()).orElse(name);
    }

    private String getTranslation() {

        String lang = LocaleContextHolder.getLocale().getLanguage();
        String country = LocaleContextHolder.getLocale().getCountry();
        String localeFull = lang + "-" + country;

        if (localeFull.equals("en-US")) {
            return null;
        }

        for (Translation translation : this.translations) {
            if (translation.getLanguage().getLanguageCode().equals(localeFull)) {
                return translation.getName();
            }
        }
        return null;
    }

}
