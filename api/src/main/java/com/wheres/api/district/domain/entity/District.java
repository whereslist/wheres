package com.wheres.api.district.domain.entity;

import com.wheres.api.city.domain.entity.City;
import com.wheres.api.text.domain.entity.Text;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class District {
    private Long id;
    @Getter(AccessLevel.NONE)
    private String name;
    private Text text;
    private City city;

    public String getName() {
        return this.text.translate(name);
    }
}
