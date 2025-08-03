package com.wheres.api.language.domain.entity;

import lombok.*;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "languageCode")
@ToString(of = {"languageCode", "languageName"})
public class Language implements Serializable {
    @Serial
    private static final long serialVersionUID = 4085002787332550456L;
    private String languageCode;
    private String languageName;
}
