package com.wheres.api.nationality.domain.entity;

import com.wheres.api.country.domain.entity.Country;
import com.wheres.api.text.domain.entity.Text;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class Nationality {
    private Long id;
    @Getter(AccessLevel.NONE)
    private String name;
    private Country country;
    private Text text;

    public String getName() {
        return this.text.translate(name);
    }

}
