package com.whereslist.api.country.domain.entity;

import com.whereslist.api.translation.domain.entity.Text;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class Country {
    private Long id;
    private Text text;
    @Getter(AccessLevel.NONE)
    private String name;

    public String getName() {
        return this.text.translate(name);
    }
}
