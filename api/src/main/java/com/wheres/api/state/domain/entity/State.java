package com.wheres.api.state.domain.entity;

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
public class State {
    Long id;
    Text text;
    Country country;

    public String getName(Locale locale) {
        return this.text.translate(locale);
    }
}
