package com.wheres.api.city.domain.entity;

import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.text.domain.entity.Text;
import com.wheres.api.timezone.domain.entity.TimeZone;
import lombok.*;

import java.util.Locale;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class City {
    private Long id;
    private Text text;
    private TimeZone timeZone;
    private Region region;

    public String getName(Locale locale) {
        return this.text.translate(locale);
    }
}
