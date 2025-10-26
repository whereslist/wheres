package com.wheres.api.region.domain.entity;

import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.text.domain.entity.Text;
import lombok.*;

import java.util.Locale;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "regionCode")
@ToString(of = {"regionCode", "name"})
public class Region {
    String regionCode;
    String name;
    String regionShortCode;
    Country country;
    Text text;
    String regionFullCode;

    public String getName(Locale locale) {
        if (this.text == null) {
            return this.name;
        }
        return this.text.translate(locale);
    }
}
