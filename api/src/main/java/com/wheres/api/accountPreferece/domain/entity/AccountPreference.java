package com.wheres.api.accountPreferece.domain.entity;

import com.wheres.api.language.domain.entity.Language;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = {"id"})
@ToString(of = {"id"})
public class AccountPreference {
    private Long id;
    private Language language;

    public String getLanguageCode() {
        return language.getLanguageCode();
    }

    public String getLanguageName() {
        return language.getLanguageName();
    }

}
