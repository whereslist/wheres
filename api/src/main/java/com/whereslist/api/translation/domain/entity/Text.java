package com.whereslist.api.translation.domain.entity;

import com.whereslist.api.shared.util.LocaleUtil;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class Text {
    private Long id;
    private List<Translation> translations = new ArrayList<>();

    public String translate(String name) {
        return Optional.ofNullable(getTranslation()).orElse(name);
    }

    private String getTranslation() {
        var localeFull = LocaleUtil.getLocaleFull();
        var defaultLocale = LocaleUtil.DEFAULT_LOCALE;

        if (localeFull.equals(defaultLocale)) {
            return null;
        }

        for (var translation : this.translations) {
            if (translation.getLanguage().getLanguageCode().equals(localeFull)) {
                return translation.getName();
            }
        }
        return null;
    }
}
