package com.wheres.api.country.domain.entity;

import com.wheres.api.text.domain.entity.Text;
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
