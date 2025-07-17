package com.whereslist.api.sectionCategory.domain.entity;

import com.whereslist.api.translation.domain.entity.Text;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class SectionCategory {
    private Long id;
    @Getter(AccessLevel.NONE)
    private String name;
    private Text text;

    public String getName() {
        return this.text.translate(name);
    }
}
