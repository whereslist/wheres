package com.wheres.api.sectionCategory.domain.entity;

import com.wheres.api.text.domain.entity.Text;
import lombok.*;

import java.util.Locale;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class SectionCategory {
    private Long id;
    private Text text;

    public String getName(Locale locale) {
        return this.text.translate(locale);
    }
}
