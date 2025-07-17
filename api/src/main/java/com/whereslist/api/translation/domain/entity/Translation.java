package com.whereslist.api.translation.domain.entity;

import com.whereslist.api.language.domain.Language;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class Translation {
    private Long id;
    private String name;
    private Language language;
}
