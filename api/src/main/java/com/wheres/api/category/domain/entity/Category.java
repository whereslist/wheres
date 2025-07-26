package com.wheres.api.category.domain.entity;

import com.wheres.api.sectionCategory.domain.entity.SectionCategory;
import com.wheres.api.text.domain.entity.Text;
import lombok.*;

@Getter
@Setter(AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id", "name"})
public class Category {
    private Long id;
    @Getter(AccessLevel.NONE)
    private String name;
    private Text text;
    private SectionCategory sectionCategory;

    public String getName(){
        return this.text.translate(name);
    }
}
