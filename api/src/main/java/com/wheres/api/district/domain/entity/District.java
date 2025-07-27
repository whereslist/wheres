package com.wheres.api.district.domain.entity;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.text.domain.entity.Text;
import lombok.*;

import java.util.Locale;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class District {
    private Long id;
    private Text text;
    private City city;

    public String getName(Locale locale) {
        return this.text.translate(locale);
    }
}
