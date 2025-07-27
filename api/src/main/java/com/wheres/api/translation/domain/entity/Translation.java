package com.wheres.api.translation.domain.entity;

import com.wheres.api.language.domain.entity.Language;
import com.wheres.api.text.domain.entity.Text;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class Translation {
    private Long id;
    private String name;
    private Language language;

    public String getLanguageCode() {
        return language != null ? language.getLanguageCode() : null;
    }
}