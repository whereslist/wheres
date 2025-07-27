package com.wheres.api.category.domain.entity;

import com.wheres.api.sectionCategory.domain.entity.SectionCategory;
import com.wheres.api.text.domain.entity.Text;
import lombok.*;

import java.util.Locale;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class Category {
    private Long id;
    private Text text;
    private SectionCategory sectionCategory;

    public String getName(Locale locale) {
        return this.text.translate(locale);
    }
}
