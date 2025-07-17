package com.whereslist.api.city.domain.entity;

import com.whereslist.api.state.domain.entity.State;
import com.whereslist.api.timezone.entity.TimeZone;
import com.whereslist.api.translation.domain.entity.Text;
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
