package com.wheres.api.language.domain.entity;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "languageCode")
@ToString(of = {"languageCode", "languageName"})
public class Language {
    private String languageCode;
    private String languageName;
}
