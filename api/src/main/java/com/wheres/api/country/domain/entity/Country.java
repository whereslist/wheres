package com.wheres.api.country.domain.entity;

import com.wheres.api.text.domain.entity.Text;
import lombok.*;

import java.util.Locale;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class Country {
    private Long id;
    private Text text;

    public String getName(Locale locale) {
        return this.text.translate(locale);
    }
}
