package com.whereslist.api.category.domain.entity;

import com.whereslist.api.sectionCategory.domain.entity.SectionCategory;
import com.whereslist.api.translation.domain.entity.Text;
import lombok.*;

@Getter
@Setter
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
