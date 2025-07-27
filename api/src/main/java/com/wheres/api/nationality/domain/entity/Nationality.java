package com.wheres.api.nationality.domain.entity;

import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.text.domain.entity.Text;
import lombok.*;

import java.util.Locale;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class Nationality {
    private Long id;
    private Country country;
    private Text text;

    public String getName(Locale locale) {
        return this.text.translate(locale);
    }

}
