package com.wheres.api.city.domain.entity;

import com.wheres.api.state.domain.entity.State;
import com.wheres.api.timezone.entity.TimeZone;
import com.wheres.api.text.domain.entity.Text;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class City {
    private Long id;
    @Getter(AccessLevel.NONE)
    private String name;
    private Text text;
    private TimeZone timeZone;
    private State state;

    public String getName() {
        return this.text.translate(name);
    }
}
