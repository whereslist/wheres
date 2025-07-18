package com.wheres.api.state.domain.entity;

import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.text.domain.entity.Text;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class State {
    Long id;
    Text text;
    Country country;
    @Getter(AccessLevel.NONE)
    String name;

    public String getName() {
        return this.text.translate(name);
    }
}
