package com.whereslist.api.language.domain;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "languageCode")
@ToString(of = {"languageCode", "languageName"})
public class Language {
    private String languageCode;
    private String languageName;
}
