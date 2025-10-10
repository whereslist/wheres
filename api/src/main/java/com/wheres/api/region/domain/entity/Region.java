package com.wheres.api.region.domain.entity;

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
public class Region {
    Long id;
    String name;
    Country country;
    String regionCode;
    Text text;
    String regionFullCode;

    public String getName(Locale locale) {
        if(this.text == null) {
            return this.name;
        }
        return this.text.translate(locale);
    }
}
