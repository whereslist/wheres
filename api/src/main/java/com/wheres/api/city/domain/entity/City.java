package com.wheres.api.city.domain.entity;

import com.wheres.api.region.domain.entity.Region;
import com.wheres.api.timezone.domain.entity.TimeZone;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(of = {"id"})
public class City {
    private Long id;
    private String name;
    private TimeZone timeZone;
    private Region region;
}
