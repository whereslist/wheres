package com.wheres.api.locality.domain.entity;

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
public class Locality {
    private Long id;
    private Text text;
    private City city;

    public String getName(Locale locale) {
        return this.text.translate(locale);
    }
}
