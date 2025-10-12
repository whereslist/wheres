package com.wheres.api.sectionCategory.domain.entity;

import com.wheres.api.text.domain.entity.Text;
import lombok.*;

import java.util.Locale;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class SectionCategory {
    private UUID id;
    private Text text;

    public String getName(Locale locale) {
        return this.text.translate(locale);
    }
}
