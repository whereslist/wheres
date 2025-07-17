package com.whereslist.api.nationality.domain.entity;

import com.whereslist.api.country.domain.entity.Country;
import com.whereslist.api.translation.domain.entity.Text;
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
